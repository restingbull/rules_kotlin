import com.google.common.collect.ImmutableList

data class Holder(val items: ImmutableList<String>)

data class StringHolder(val s: String)

data class MutableHolder(var items: MutableList<String>)
