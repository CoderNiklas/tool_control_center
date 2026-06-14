// Global settings for whole project
ThisBuild / scalaVersion := "3.7.4" // LTS Version von Scala 3
ThisBuild / version      := "0.1.0-SNAPSHOT"

// 1. Main project, links all modules
lazy val root = (project in file("."))
  .aggregate(core, desktop)
  .settings(
    name := "systemd-dashboard-root"
  )

// 2. Core module, backend with systemd logic
lazy val core = (project in file("core"))
  .settings(
    name := "systemd-dashboard-core",
    
    // Adds the main class in the core module
    Compile / mainClass := Some("dashboard.core.Main"),

    // Dependencies
    libraryDependencies ++= Seq(
      "com.lihaoyi" %% "os-lib"  % "0.9.3",
      "com.lihaoyi" %% "upickle" % "3.1.4"
    )
  )

// 3. Desktop module
lazy val desktop = (project in file("desktop"))
  .dependsOn(core)
  .settings(
    name := "systemd-dashboard-desktop"
  )