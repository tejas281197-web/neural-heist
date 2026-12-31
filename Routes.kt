import java.io.File
import kotlin.math.*
fun main(){
    val nodes=(0..95).map { i ->
        val a=PI*i/8-PI/2
        val r=84+2.21*i
        listOf((403+r*cos(a)).roundToInt(),(404+r*sin(a)).roundToInt())
    }
    val links=nodes.indices.flatMap { i -> listOf(1,16).filter { i+it in nodes.indices }.map { listOf(i,i+it) } }
    check(nodes.distinct().size==96)
    File("routes.js").writeText("const nodes=$nodes,links=$links;")
}
