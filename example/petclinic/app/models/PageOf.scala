package models

/** One page of a longer list: its items, its number from 1, and how many items there are in all. */
final case class PageOf[+A](items: Seq[A], number: Int, total: Int) {

  def pages: Int = math.max(1, (total + PageOf.Size - 1) / PageOf.Size)

  def previous: Option[Int] = Option.when(number > 1)(number - 1)
  def next: Option[Int] = Option.when(number < pages)(number + 1)

  /** The position of this page's first and last items in the whole list. */
  def from: Int = PageOf.offset(number) + 1
  def to: Int = PageOf.offset(number) + items.size
}

object PageOf {
  val Size = 5

  /** How many items come before this page. */
  def offset(number: Int): Int = (number - 1) * Size
}
