# How the system works

## One-line story
The ESP32 is the weather reporter. The Java server is the manager who decides if the campsite is open. The dashboard and the ESP32 screen are noticeboards that show the manager's decision.

## Flow
```
 DHT11 + rain sensor
        |
      ESP32  --- every 5 s: GET /weather?t=..&h=..&r=.. --->  Java server (Docker)
        ^                                                       |  WeatherRules decides
        |                                                       |  ACTIVE or PAUSED
        +------ reply: {"status":"PAUSED","reason":"Too hot"} <-+
        |                                                       |
  OLED, LEDs, buzzer                                            +--> MySQL (bookings)
                                                                +--> logs/bookings.log
                                                                        ^
 Dashboard on github.io  --- every 3 s: GET /status, /grid ------------+
 Book button on dashboard --- GET /book?name=..&phone=..&site=..&day=.. +
```

## Pause rules (WeatherRules.java)
- PAUSED when temperature is above 38 C or below 15 C, humidity is 85 % or more, or rain lasts longer than 2 hours.
- ACTIVE again when temperature is 17 to 36 C, humidity is 80 % or less and the rain timer has reset (10 minutes dry).
- The gap between 38 and 36 (and 85 and 80) stops the status flipping back and forth near a limit.
- Rain is read from the sensor value: below 2500 means wet, above 3000 means dry.
- The reason (Too hot, Too cold, Too humid, Rain for too long) is shown on the dashboard.

## Where the pause is enforced
- BookingService.book() refuses every booking while PAUSED (error 403), so even a direct link cannot book.
- The dashboard disables the Book button.
- The ESP32 shows a red LED and PAUSED on the OLED screen.
- The ESP32 shows NO SERVER if the server cannot be reached, and the dashboard shows ESP32 OFFLINE if no reading arrives for 30 seconds.

## Files
- Main.java: HTTP server and addresses (/status /weather /grid /sites /book)
- BookingService.java: the booking logic
- WeatherRules.java: the pause rules
- BookingGrid.java: 2D array of 8 sites x 7 days
- Db.java: JDBC and MySQL
- camping_esp32.ino: sensors, OLED, LEDs, buzzer, WiFi calls
- docs/: the dashboard (index.html, style.css, app.js, config.js)
