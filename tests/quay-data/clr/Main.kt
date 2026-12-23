import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import suite.runSuite

fun main(args: Array<String>) {
    Logger.setMinSeverity(Severity.Error)
    if (args.isNotEmpty() && args[0] == "--bench") quay.data.bench(args.drop(1).map { it.toInt() })
    else runSuite(suite.quayDataTests(), args)
}
