Vosk Android 0.3.75, JNA 5.18.1, Vosk small Russian model 0.22

The model is the original distribution from
https://alphacephei.com/vosk/models/vosk-model-small-ru-0.22.zip
and is licensed under Apache License 2.0. The system image installs its
unpacked files read-only so the isolated Android hotword detector can load them.

The two AARs are from Maven Central coordinates
com.alphacephei:vosk-android:0.3.75 and net.java.dev.jna:jna:5.18.1.
They retain only arm64-v8a JNI binaries, matching the BlueOS device targets.
A minimal manifest was added to the JNA AAR for Soong. JNA is used under
its Apache License 2.0 option. Upstream sources are at
https://github.com/alphacep/vosk-api and https://github.com/java-native-access/jna.

SHA-256 of the original downloads:

961d5ff98a17f4aa6de69864d0aa71fa5bac682301d2b5d17a3f24c5c99a46d4  vosk-model-small-ru-0.22.zip
ab2f8b91ac8051561aa325546b35fed9a68b36b8121bac5c6fb927525c4adfad  vosk-android-0.3.75.aar
7f053e3ec99e14dd71259c82c1c8a02738d64a13c31226b2acc170f3060951e0  jna-5.18.1.aar
