package modules

import play.api.inject.{Binding, SimpleModule, bind}

import java.time.Clock

/** The clock the forms read today's date from, so a test can set it. */
class ClockModule extends SimpleModule((_, _) => Seq[Binding[?]](bind[Clock].toInstance(Clock.systemDefaultZone())))
