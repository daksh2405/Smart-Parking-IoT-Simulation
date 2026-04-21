# IoT Automated Smart Parking System 🚗⚡

An object-oriented Java backend architecture that simulates an automated IoT parking lot. The system dynamically routes vehicles based on classification (Standard vs. EV) and utilizes File I/O to generate a live, auto-refreshing HTML/CSS telemetry dashboard.

## 🌟 Key Features
* **Dynamic Spatial Allocation:** Multi-pass search algorithms prioritize EV charging spots for electric vehicles while falling back to standard bays to prevent gridlock.
* **Live Web Telemetry:** The Java backend automatically generates and rewrites a `dashboard.html` file upon every sensor trigger, creating a live frontend visualization without requiring browser refreshes.
* **Persistent Auditing:** Timestamped logs of all vehicle ingress/egress events and system boot/shutdown states are permanently recorded in a localized text database.
* **Session Management:** Automated historical log parsing prevents data overwriting across multiple system reboots.

## 🛠️ Tech Stack
* **Backend System:** Java (JDK 21)
* **Architecture:** Object-Oriented Programming (Polymorphism, Inheritance), File I/O
* **Frontend Generation:** HTML5, CSS3

## ⚙️ How to Run
1. Clone this repository to your local machine.
2. Compile the Java files using `javac *.java`.
3. Execute the program via terminal using `java Main`.
4. Open the dynamically generated `dashboard.html` file in any modern web browser to view live system updates.
