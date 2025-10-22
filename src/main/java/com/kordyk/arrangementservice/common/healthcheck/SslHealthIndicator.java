package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class SslHealthIndicator extends AbstractHealthIndicator {
    private final AppPropertiesConfig appPropertiesConfig;

    public SslHealthIndicator(final AppPropertiesConfig appPropertiesConfig) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    protected Health doHealthCheck() {
        String keyStoreLocation = appPropertiesConfig.health().cert()
                .keyStoreLocation();
        if (keyStoreLocation == null || keyStoreLocation.isBlank()) {
            return Health.unknown().withDetail("message",
                    "server.ssl.key-store not configured").build();
        }
        try (InputStream is = resolveKeyStoreStream(keyStoreLocation)) {
            if (is == null) {
                return Health.down().withDetail("error",
                        "KeyStore not found: " + keyStoreLocation).build();
            }
            CertificateHealthStatus certificateHealthStatus =
                    validateCertificates(is);

            Health.Builder builder = Health.up();
            if (certificateHealthStatus.nearestExpiry() != null) {
                builder.withDetail("nearestExpiry",
                        formatInstant(certificateHealthStatus.nearestExpiry()));
            }
            return builder.withDetail("keyStore", keyStoreLocation)
                    .withDetail("certificates",
                            certificateHealthStatus.certsInfo())
                    .build();
        } catch (Exception ex) {
            return Health.down(ex)
                    .withDetail("keyStore", keyStoreLocation)
                    .build();
        }
    }

    private CertificateHealthStatus validateCertificates(final InputStream is)
            throws KeyStoreException, IOException, NoSuchAlgorithmException,
            CertificateException {
        String keyStorePassword = appPropertiesConfig.health().cert()
                .keyStorePassword();
        KeyStore ks = KeyStore.getInstance(
                appPropertiesConfig.health().cert().keyStoreType());
        ks.load(is,
                keyStorePassword != null ? keyStorePassword.toCharArray()
                        : null);

        List<Map<String, Object>> certsInfo = new ArrayList<>();
        Instant now = Instant.now();

        Instant nearestExpiry = checkCertificateValidity(ks, now, certsInfo);
        return new CertificateHealthStatus(certsInfo, nearestExpiry);
    }

    private Instant checkCertificateValidity(
            final KeyStore ks,
            final Instant now,
            final List<Map<String, Object>> certsInfo)
            throws KeyStoreException, CertificateExpiredException,
            CertificateNotYetValidException {
        Instant nearestExpiry = null;
        Enumeration<String> aliases = ks.aliases();

        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            Certificate cert = ks.getCertificate(alias);
            if (cert instanceof X509Certificate x509) {
                x509.checkValidity(Date.from(now)); // throws if invalid
                Instant notAfter = x509.getNotAfter().toInstant();
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("alias", alias);
                info.put("subject",
                        x509.getSubjectX500Principal().getName());
                info.put("issuer", x509.getIssuerX500Principal().getName());
                info.put("notBefore",
                        formatInstant(x509.getNotBefore().toInstant()));
                info.put("notAfter", formatInstant(notAfter));
                certsInfo.add(info);
                if (nearestExpiry == null
                    || notAfter.isBefore(nearestExpiry)) {
                    nearestExpiry = notAfter;
                }
            }
        }
        return nearestExpiry;
    }

    private InputStream resolveKeyStoreStream(final String location) {
        try {
            if (location.startsWith("classpath:")) {
                String path = location.substring("classpath:".length());
                // Normalize: ClassLoader expects no leading slash
                if (path.startsWith("/")) {
                    path = path.substring(1);
                }
                InputStream in = Thread.currentThread()
                        .getContextClassLoader()
                        .getResourceAsStream(path);
                if (in == null) {
                    in = SslHealthIndicator.class.getClassLoader()
                            .getResourceAsStream(path);
                }
                if (in == null) {
                    in = SslHealthIndicator.class
                            .getResourceAsStream("/" + path);
                }
                return in;
            }
            return new FileInputStream(location);
        } catch (Exception e) {
            return null;
        }
    }


    private String formatInstant(final Instant instant) {
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC)
                .format(instant);
    }

    private record CertificateHealthStatus(List<Map<String, Object>> certsInfo,
                                           Instant nearestExpiry) {
    }
}

