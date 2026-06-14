package dashboard.core

import upickle.default.*
import scala.language.experimental.namedTypeArguments
import scala.util.Try

// Represents all valid states
enum ServiceStatus:
    case Active, Inactive, Failed, Unknown

// Datamodel for the UI
case class ServiceInfo(             // -> Wieso case class und nicht normal class?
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
                name            = props.getOrElse("Id", serviceName),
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
  def main(args: Array[String]): Unit =
    SystemdManager.getServiceInfo("cleanup-downloads.timer") match
        case Right(info) =>
            println(s"Name:        ${info.name}")
            println(s"Description: ${info.description}")
            println(s"LoadState:   ${info.loadState}")
            println(s"Active:      ${info.activeState} (${info.status()})")
            println(s"SubState:    ${info.subState}")
            
        case Left(error) =>
            println(s"Fehler beim Abrufen des Services: ${error.getMessage}")