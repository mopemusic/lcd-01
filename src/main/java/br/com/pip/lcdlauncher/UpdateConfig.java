package br.com.pip.lcdlauncher;

/** Public, compile-time repository identifier. No tokens or secrets belong in this file. */
final class UpdateConfig {
    static final String REPO = "mopemusic/lcd-01";
    static final String MANIFEST = "https://api.github.com/repos/"+REPO+"/releases/latest";
    static final String RELEASE_PREFIX = "/"+REPO+"/releases/download/";
    static boolean enabled(){return REPO.matches("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+");}
}
