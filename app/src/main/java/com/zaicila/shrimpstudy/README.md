# Alicia - working alone

## ShrimpStudy
> This application reflects the ideas of ubiquitous computing as it is able to function with little
to no button inputs once the app is started. By utilising the accelerometer to understand if the 
device is stationary, a proximity sensor to see if the phone is face down on a surface, and if the 
phone is charging or not, an automatic timer to track when you are studying can be activated and a 
pomodoro timer will be activated to help keep track of your studying. This implementation allows 
for the user to start these timers without needing to pick up the phone constantly which can cause 
distractions. Sometimes you pick up your phone to check something and then you end up scrolling on 
Instagram for an extra hour. This app aims to prevent that by making the timers automatic once you 
turn the tool on.
> 
## Sensors
> The accelerometer is used to keep track of the phone's position: whether it is facing up, or 
facing down with the Z-axis. It is also used to make sure that the phone is stationary for 5-10 
seconds (depending on the option selected) before starting timers to infer that you are truly 
studying and not just holding the phone extremely still while scrolling on it. The proximity sensor 
is used when the keep face up toggle is not on, so that the phone can detect that it is face down 
against a surface and not another position (laying on your back with the phone still and you're 
staring at it). Then the charging status is also grabbed to make sure that the phone is not 
on a bedside table charging because this can unintentionally trigger a study session if the 
monitoring is turned on. There is an option to turn this off if you wish to have study sessions 
while the phone is charging. 

## Background task
> ShrimpStudy has a foreground service in service/StudyMonitoringService.kt through the 
StudyMonitoringService class. This allows the application to continue monitoring sensor readings 
and tracking study sessions even when the application is minimised or the phone isl ocked. The 
service collects accelerometer and proximity sensor readings, checks the device's battery level and
charging status, and evaulates the user's study context every second. It also manages the study 
session timer and Pomodoro focus and break intervals independently of the application's interface.
When monitoring is activated, a persistent notification is disaplys teh current study time or 
remaining break time. The service also uses partial wake lock to support continued processing when 
the phone's screen is turned off. A timestamped background check is recorded every 15 seconds and 
can be viewed on the Context Logic screen. 
> To see the background task, open ShrimpStudy and enable the pomodoro if wanted, then press start
monitoring on the dashboard. Minimize the application or lock the phone, then place the phone in 
the selected study orientation and leave stationary for approximately 5 or 10 seconds. Reopen the 
application to see that the study timer has progressed. Also navigate to the Context Logic screen 
to view timestamped background checks and study detection events recorded when the app wasn't open.

## Data Persistence
> ShrimpStudy uses preferences DataStore for both context history and user settings. Persistence is
is implemented in data/StudyStore.kt through the StudyStore class. Both types of data are stored 
locally on the device and are available even after the application is closed and reopened. Room is 
not used. Context history stores the history of background monitoring (starting background 
monitoring, detection of a study session, pausing of a study session and accumulated time, pomodoro
completion focus and break intervals, background checks with accumulated study time and battery 
percentages recorded every 15 seconds). User preferences are stored using Boolean and interger keys 
in DataStore (for light/dark mode, pomodoro enabled, pomodoro focus and break duration, whether 
study sessions are allowed while phone is charging, and if the study orientation is face up or face
down).

## Testing:
1. Used for studying for another CS class final. Set the pomodoro for 30 minutes, and a break time 
at 10 minutes. Kept phone on table nearby while studying. I expected to not have the urge or need
to check my phone and still be notified when I'm supposed to take a break or stop. This did happen.
2. Second testing, studying for same class. Set up the same as previously, but had option to keep 
phone face up. Had more distraction since every time I got a notification I was tempted to glance 
at my phone when a notification appeared. App functioned correctly though. 
3. Doing work for MQP, had phone turned on for charging. Forgot about the timer and the app ended 
up running for longer than intended. 

## Limitations:
1. Accelerometer: 8 m/s^2 was chosen because it is almost 2 m/s^2 than gravitational acceleration 
which allows for minor tilting or for uneven surfaces. Movement threshold allows for small 
fluctuations without incorrectly classifying the phone as moving. One second stationary req. allows
prevention of temporary movements from triggering study detection.
   - Face-down orientation: Z-axis acceleration < -8m/s^2
   - Face-up orientation: Z-axis acceleration is greater than 8 m/s^2
   - Movement: combined change across X, Y, and Z axes exceed 0.4 m/s^2 between consecutive 
   accelerometer readings
   - Stationary: No significant movement being detected for at least one second
2. Proximity Sensor: When the phone is face-down, a near reading provides additional confidence
that the phone is placed onto a surface, but since these sensors can differ on different devices, a
far reading just increases the detection delay instead of preventing the study detection entirely
3. Battery and Charging status: By default, study sessions aren't detected while the phone is 
charging but users can choose to override this. Can be useful if phone is low battery and you want 
to charge phone when studying
4. Timer states are not kept like the history and settings (timers will continue while the 
foreground service is running, but an interrupted session is not automatically restored if the 
service is terminated)

## Changes from FP_1
- Added functionality for the Pomodoro timer
- Added theme for both light and dark mode
- Added sensors for battery status and proximity
- Added context logs
- Updated privacy screen to show all permissions asked 
- Toggles for battery status and if phone should be face up or face down
- Added timer for study session
- Added foreground service for timers
- Feedback was not given/not visible so couldn't not implement changes based on that

## References
Android Developers
- SensorManager and SensorEventListener documentation
- ViewModel and StateFlow documentation
- Position sensors
- Monitor the Battery Level and Charging State
- Motion sensors
- Foreground Services
- Foreground Service Types
- Wake Locks
- Notification Runtime Permission
- SystemClock
- Datastore
- JSONArray

## AI Assistance
- Used for debugging
- Used for user interface design
- Consultation for how to put ideas into coding logic