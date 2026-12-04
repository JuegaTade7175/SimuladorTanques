# ProGuard transforma el JAR de la aplicacion. No procesa el EXE lanzador.
-injars target/SimuladorTanques.jar
-outjars target/SimuladorTanques-ofuscado.jar
-libraryjars lib
-libraryjars <java.home>/lib/rt.jar
-printmapping target/obfuscation.map

-keep public class com.ejercito.simulador.SimuladorPrincipal {
    public static void main(java.lang.String[]);
}

-keepclasseswithmembernames class * {
    native <methods>;
}
-keepattributes Signature, *Annotation*, EnclosingMethod, InnerClasses, Exceptions

-dontoptimize
-dontshrink
