&nbsp;&nbsp;&nbsp;&nbsp;The Arrangement Service is the entry point to the LMS API for managing groups and their learning process. Through the Arrangement Service, the client can create, update and monitor groups and other things related to the group lifecycle.

&nbsp;&nbsp;&nbsp;&nbsp;🔐 The client has the following roles: administrator, manager. At the same time, a client can have multiple roles.

&nbsp;&nbsp;&nbsp;&nbsp;Arrangement Service API provides the following operations:

&nbsp;&nbsp;&nbsp;&nbsp;Create group</br>
&nbsp;&nbsp;&nbsp;&nbsp;Update group</br>
&nbsp;&nbsp;&nbsp;&nbsp;Add group member</br>
&nbsp;&nbsp;&nbsp;&nbsp;Deactivate group member</br>
&nbsp;&nbsp;&nbsp;&nbsp;Set schedule</br>
&nbsp;&nbsp;&nbsp;&nbsp;Update schedule

&nbsp;&nbsp;&nbsp;&nbsp;During the creation of a new group, there is an inevitable attachment of the curriculum from the Course Service via its REST API. Since the curriculum does not change frequently, it needs to be cached at the HTTP level. User Profile must be contacted to gain access to the group member.

&nbsp;&nbsp;&nbsp;&nbsp;When creating a schedule, the Arrangement Service must configure a subscription to schedule-related events via the Notification Service REST API.  Arrangement Service members should monitor schedule related events (notification of future and currently starting lessons) at cron-defined intervals and send commands to Notification Service to send notifications. These commands are sent asynchronously by writing them to a Kafka-topic. The format of the messages is described in the specification (see EventRequestDto).