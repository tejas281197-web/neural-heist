plugins { application; kotlin("jvm") version "2.3.21" }
repositories { mavenCentral() }
dependencies {
 implementation("com.badlogicgames.gdx:gdx:1.13.1")
 implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:1.13.1")
 runtimeOnly("com.badlogicgames.gdx:gdx-platform:1.13.1:natives-desktop")
}
application { mainClass.set("DesktopKt") }
