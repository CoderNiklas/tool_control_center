package dashboard.core

import upickle.default.*
import scala.language.experimental.namedTypeArguments
import scala.util.Try

// Represents all valid states
enum ServiceStatus:
    case Active, Inactive, Failed, Unknown

// Datamodel for the UI
case class ServiceInfo(
    name:           String,
    description:    String,
    loadState:      String,
    activeState:    String,
    subState:       String,
    unitFileState:  String
) {
    // Helper method to translate string status in enum status
    def status(): ServiceStatus = {
        activeState match
            case "active"   => ServiceStatus.Active
            case "inactive" => ServiceStatus.Inactive
            case "failed"   => ServiceStatus.Failed
            case _          => ServiceStatus.Unknown
    }
}

object SystemdManager:
    // Creates JSON-Reader at compile time
    given Reader[ServiceInfo] = macroR

    /** Returns information of a service as ServiceInfo.
      * @param serviceName Name of the service as a string.
      */
    def getServiceInfo(serviceName: String): Either[Throwable, ServiceInfo] = {
        Try {
            // Get text data
            val rawText = os.proc("systemctl", "--user", "show", serviceName)
                .call()
                .out
                .text()

            // Extract data
            val props: Map[String, String] = rawText
                .linesIterator     
                .filter(_.contains("="))
                .map { line =>
                    val parts = line.split("=", 2)
                    parts(0) -> parts(1)
                }
                .toMap

            // Convert into ServiceInfo datastructure
            ServiceInfo(
                name            = props.getOrElse("Id", s"$serviceName was not found."),
                description     = props.getOrElse("Description", ""),
                loadState       = props.getOrElse("LoadState", "unknown"),
                activeState     = props.getOrElse("ActiveState", "unknown"),
                subState        = props.getOrElse("SubState", "unknown"),
                unitFileState   = props.getOrElse("UnitFileState", "unknown")
            )
        }.toEither
    }

    /** Starts / stops a given service.
      * @param serviceName The name of the service to toggle as a string.
      * @param start Wether the service should be started or stopped.
      * @returns True if sucessfull, else false.
      */
    def toggleService(serviceName: String, start: Boolean): Boolean = {
        val action = if start then "start" else "stop"
        val result = os.proc("systemctl", "--user", action, serviceName)
            .call(check=false)

        // Returns true if exited without problems, else false   
        result.exitCode == 0
    }

object Main:
  def main(): Unit =
    val serviceName: String = "cleanup-downloads.timer"
    SystemdManager.getServiceInfo(serviceName=serviceName) match
        case Right(serviceInfo) =>
            println(s"Name:        ${serviceInfo.name}")
            println("------------------------------------------")
            println(s"Description: ${serviceInfo.description}")
            println(s"LoadState:   ${serviceInfo.loadState}")
            println(s"Active:      ${serviceInfo.activeState} (${serviceInfo.status()})")
            println(s"SubState:    ${serviceInfo.subState}")
            
        case Left(error) =>
            println(s"Error while requesting service $serviceName: ${error.getMessage}")