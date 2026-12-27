package repositories

import anorm.SqlParser.str
import anorm.{Error, RowParser, SqlMappingError, SqlResult, Success}

/** Columns that hold the code of an enum's value. */
object Codes {

  /** Reads the column as the value with that code, and fails on a code the service does not know. */
  def column[A](name: String)(withCode: String => Option[A]): RowParser[A] = RowParser[A] { row =>
    str(name).apply(row).flatMap { code =>
      withCode(code).fold[SqlResult[A]](Error(SqlMappingError(s"'$code' is not a known $name")))(Success(_))
    }
  }
}
