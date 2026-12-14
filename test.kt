fun hourSpread(hours: List<Int>): Int {
    var i = 1
    var maxInt = hours[0]
    var minInt = hours[0]
    if (hours.size == 1) {
        return 0
    } else {
        while (i < hours.size) {
            if (hours[i] > maxInt) {
                maxInt = hours[i]
            }
            if (hours[i] < minInt) {
                minInt = hours[i]
            }
            i += 1
        }
    }
    return maxInt - minInt
}

fun allPositive(quantities: List<Int>): Boolean
{
    if (quantities.size == 0)
    {
        return false
    }

    var i = 0
    while (i < quantities.size)
    {
        if (quantities[i] <= 0)
        {
            return false
        }
        i++
    }
    return true
}

fun subtotal(price:Double, qty:Int): Double = price * qty
println(subtotal(12.5, 2))

val bonus: Int? = null
println(bonus?.plus(10))

fun mostFrequentId(ids: List<int>): Int
{
    
}