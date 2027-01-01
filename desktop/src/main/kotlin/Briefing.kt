import com.badlogic.gdx.Input.Keys.*
import javax.imageio.ImageIO
import java.io.File

fun Dial.brief(p:Pilot,format:Format,second:Boolean,ring:Boolean){
    val solo=format==Format.SOLO||format==Format.CAMPAIGN
    val first=!solo&&!second
    g.color=ink
    g.fillRect(0,0,1440,910)
    badge(202,101,p.icon,44)
    text("N O C T U R N E    /    "+format.title.uppercase()+"    /    "+(if(solo)"QUICK START" else if(first)"PLAYER 1" else "PLAYER 2"),275,80,18,gold)
    text("Welcome, "+p.name,273,143,48,pale,false,true)
    text(format.rule,160,202,24,mint)
    tile(160,238,1120,155)
    jewel(221,313,gold,22)
    text("Steal the three gold prisms",282,287,28,gold)
    text("Follow the circular tracks and cross bridges to change rings. Bridges shift every 7 seconds.",282,330,21)
    text("After collecting all three, escape through the gate at the top of the outer ring.",282,364,21)
    tile(160,411,1120,155)
    badge(220,486,0,30)
    text(if(ring)"Ring controls" else "Screen controls",282,458,28,mint)
    val move=when{
        first&&ring->"A / D circle the vault. W goes inward and S goes outward."
        first->"Use W, A, S and D to follow the mint direction arrows."
        ring->"Left / Right circle the vault. Z or Up goes inward. X or Down goes outward."
        else->"Use the arrow keys to follow the mint arrows. Z goes in and X goes out."
    }
    text(move,282,501,21)
    val controls=if(first)"Q reverses and E stops." else if(second)"Slash reverses and period stops." else "Space reverses and S stops."
    text(controls+" Click a node to route there.",282,535,21)
    tile(160,584,1120,128)
    dot(220,648,25,red);dot(220,648,16,ink);dot(220,648,8,red)
    text("Stay ahead of the hunters",282,631,28,red)
    text("Each hit costs a shield. Press "+(if(second)"7" else "1")+" to send a decoy. Green sparks restore energy.",282,677,21)
    tile(180,741,505,73)
    text("H     Open full guide",432,787,24,pale,true)
    g.color=gold;g.fillRoundRect(775,741,485,73,20,20)
    text("ENTER     "+(if(first)"Set up Player 2" else "Continue"),1017,787,24,ink,true)
    text("Shown once per nickname on this computer. Esc returns to setup.",720,866,18,muted,true)
}

fun checkBriefing(){
    val game=GameWindow(null)
    game.seenPilots=mutableSetOf()
    game.openLobby(false)
    game.draft=Pilot("Nova")
    game.key(ENTER)
    check(game.briefing!=null && game.lobby)
    game.dial.brief(game.briefing!!,Format.SOLO,false,true)
    ImageIO.write(game.dial.image,"png",File("build/first-run.png"))
    game.key(H);check(game.help);game.key(H);check(!game.help&&game.briefing!=null)
    game.key(ESCAPE);check(game.seenPilots!!.isEmpty())
    game.key(ENTER);game.key(ENTER);check(!game.lobby)
    game.openLobby(true);game.draft=Pilot("NOVA");game.key(ENTER)
    check(!game.lobby&&game.briefing==null)
    game.openLobby(true);game.changeFormat(Format.TEAM)
    game.draft=Pilot("One");game.key(ENTER);check(game.briefing!=null)
    game.key(ENTER);check(game.second)
    game.draft=Pilot("Two");game.key(ENTER);check(game.briefing!=null)
    game.key(ENTER);check(game.match!!.ready && game.seenPilots!!.size==3)
    println("First-time, returning, cancel, full guide and both multiplayer profiles passed")
}


