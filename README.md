# Overview
This little project is more for me to involve and learn Scala than it is for a practical use.
Nevertheless the aim is to build some small little useful scripts that help day to day operating system
usage, such as automating routine tasks.
This page specifically contains a dashboard like application, that views and controls these helper
programs in an interactive way.
The repositories for each helper script itself can be found on my account.

---

# Aims
These are a few more or less simple aims this software should be capable of.
1. Core
   - Get detailed information of each script (all of them are supposed to run as systemd units)
   - Be able to view and manipulate their states by wrapping systemctl commands
2. Appearance
   - A rather game-like render of the actual data, that it feels like the independent systems are alive and like little worker doing their tasks.
   - Desktop Application
   - CLI Version
   - Web Application

The main aim is to provide compatibility by all three rendering menthods using the same backend, working like
an API. The user experience should be at least somewhat feel like playing a little game. This whole ambition
is for me to earn some skills and experience in various topics when it comes to program with Scala.
