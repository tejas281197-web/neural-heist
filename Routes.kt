import java.io.File
fun main(){
    val rows=listOf(
        ".......#.......",
        ".##.##...##.##.",
        ".##.###.###.##.",
        ".....#...#.....",
        ".##....#....##.",
        "...#.#####.#...",
        "##...........##",
        "...#.#####.#...",
        ".##....#....##.",
        ".....#...#.....",
        ".##.###.###.##.",
        ".##.##...##.##.",
        ".......#.......")
    val grid=rows.joinToString("")
    val cells=grid.indices.filter{grid[it]=='.'}
    val edges=grid.indices.map{i->listOf(-15,1,15,-1).filter{d->i in cells && i+d in cells && (d%15==0 || i/15==(i+d)/15)}}
    val dist=grid.indices.map{start->
        val cost=MutableList(grid.length){999}
        if(start in cells){
            val q=ArrayDeque<Int>()
            q.add(start)
            cost[start]=0
            while(q.isNotEmpty()){
                val x=q.removeFirst()
                for(d in edges[x]) if(cost[x+d]==999){
                    cost[x+d]=cost[x]+1
                    q.add(x+d)
                }
            }
            check(cells.all{cost[it]<999 && edges[it].size>=2})
        }
        cost
    }
    File("routes.js").writeText("const edges=$edges,dist=$dist;")
}
