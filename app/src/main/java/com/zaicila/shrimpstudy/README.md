# Alicia - working alone

## ShrimpStudy
> This application aims to help students track study sessions by length of time by which their phone
is face-down or face-up for a set period of time and not moving. This can also trigger a
customisable Pomodoro timer if the option is selected. If the app is enabled, this process can be
triggered hands free and won't be another distraction for students that requires them to pick up
their phone (which can lead to going on other apps on their phone before studying). The app needs
to track the orientation of the phone using the accelerometer and a proximity sensor (implicit
sensor input) to understand user context while allowing for minimal interaction

## Plan for requirements
> As stated before, the primary hardware sensor will be the accelerometer to see the phone's
orientation and movement. The proximity sensor will also be used to improve the context detection
(to avoid a false positive to activate, ex. student is looking at phone while laying down and
doesn't move, thus triggering the app unintentionally). The application uses the phone's screen
state as an additional virtual context signal. Combining all these, ShrimpStudy can determine if
the user is studying. Study sessions and context events will be stored with Room, and user
preferences will be stored using DataStore

## Risks and Hidden Costs
> One of the difficulties include actually determining if the user is studying based on the sensor
readings. If a phone is stationary and facedown that doesn't necessarily mean the the user is
studying. Another challenge is monitoring sensors when the application is not visible since Android
restricts background sensor access. The app may require a foreground service for seamless continuous
monitoring.

## Project Requirements Checklist
- Context Sensors *(In progress)*
    - Accelerometer *(Done)*
    - Proximity *(Not started)*
    - Screen on/off *(Not started)*
- Background Task *(Not started)*
  - ForegroundService
- Persistence *(Not started)*
    - Previous study session lengths; Room
    - User preferences; DataStore
- MMVVM Architecture *(In progress/Done?)*
    >  Still actively developing app but structure is there already
- Bottom Navigation Bar *(In progress)*
  - Dashboard *(In progress)*
  - Context Logic *(Not started)*
  - Privacy *(In progress)*
  - Settings *(In progress)*
- Adaptive Theme *(In progress)*
    - Orientation 
    - Light/Dark mode *(Done)*
    - Custom Theme 
- Extra *(Not started)*
    - Pomodoro timer

## Testing Instructions
1. Install and launch ShrimpStudy on Android phone
2. Open Dashboard and observe live accelerometer readings
3. Hold or move the phone to verify that the values change
4. Place (or steadily hold) phone face up on a flat service to verify Study Mode isn't active
5. Turn phone (or steadily hold) face down and leave it still to see that Study Mode is activated
6. Press on navigation buttons to see that navigation bar works. Should show placeholder text for
   each screen.

## References
Android Developers
-SensorManager and SensorEventListener documentation
-ViewModel and StateFlow documentation