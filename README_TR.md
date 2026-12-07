# 📱 Senioren Launcher 🛡️ (v1.5.0)

**🌐** [English](README.md) · [Русский](README_RU.md) · [Nederlands](README_NL.md) · [Deutsch](README_DE.md) · [Français](README_FR.md) · **Türkçe** · [العربية](README_AR.md)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25-brightgreen.svg)](PRIVACY_EN.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**Yaşlılarımız için dürüst, açık kaynaklı Android başlatıcısı. Teknolojiyi yeniden erişilebilir, güvenli ve insani kılmak için yapıldı.**

%100 ücretsiz ve açık kaynak: izleyici yok, reklam yok, kendi bulutumuz yok.

---

## 🔗 Birlikte çalışan iki uygulama
1. **Senioren Launcher** (bu uygulama) **yaşlının telefonuna** kurulur. Ana ekranı basit ve güvenli bir ekranla değiştirir ve aile üyelerinden gelen komutları yerine getirir.
2. **[Senioren Launcher Nanny](https://github.com/yhurynovich/senioren-launcher-nanny)** **bakıcının kendi telefonuna** kurulur. Bu komutları gönderir ve yanıtları gösterir: pil, konum, takvim ve daha fazlası.

Başlatıcının kurulum sihirbazında iki düğme de (*BEN BAKICIYIM* / *BEN KULLANICIYIM*) o telefona aynı başlatıcıyı kurar; yalnızca adımlar farklıdır.

---

## 📥 Kurulum
- APK'yı [son sürümden](https://github.com/yhurynovich/senioren-launcher-ru/releases/latest) indirin ve telefonda açın.
- Sonrasında başlatıcı kendini GitHub'dan günceller. Xiaomi telefonlarda Android, her güncellemede bir kez dokunulması gereken bir "Güncelle" ekranı gösterir.
- Sihirbaz önce dili, sonra gizlilik onayını sorar; ardından izinler, SOS kişileri ve ayarlar PIN'i boyunca yol gösterir.

---

## 🌟 Neden Senioren Launcher?
Çoğu akıllı telefon onlarla büyümüş kişiler için yapılmıştır. Bu başlatıcı yaşlılar için katı kurallara uyar:
- **Öğrenecek bir şey yok:** kaydırma hareketi veya gizli menü yok; her şey görünür.
- **Kolay görülür:** çok büyük düğmeler, yüksek kontrastlı temalar ve 36'ya kadar yazı boyutu.
- **Ses ve dokunuş:** alarmlar ve hava durumu sesli okunur, her dokunuşta titreşim.
- **Huzur:** reklam yok, gereksiz bildirim veya açılır pencere yok.

---

## ✨ Başlıca özellikler

### 🏠 Ana ekran
- **1×1, 2×3 veya 3×4 kutucuklu düzenler.** Satır sayısı boş ekran yüksekliğine ve yazı boyutuna göre ayarlanır, böylece kutucuklar asla kesilmez; fazla kutucuklar kaydırılabilen sayfalara geçer.
- **Sürüklemeden kutucuk taşıma:** bir kutucuğa uzun basın ve büyük **"◀ Önce"** ve **"Sonra ▶"** düğmelerini kullanın. Her adım geri alınabilir.
- Cevapsız aramalar ve okunmamış mesajlar için **rozetler**; alarm ekranında **gece lambası**.
- **Ayarlar, bakıcının sihirbazda seçtiği bir PIN ile korunur.** PIN karma (hash) olarak saklanır ve 5 yanlış denemeden sonra bir süre kilitlenir.
- **Toparlama:** ekran 10 dakika kapalı kaldıktan sonra başlatıcı ana ekrana döner ve artık kullanılmayan uygulamaları kapatır.

### 💬 Yerleşik Telegram
- Telegram sohbetleri (özel ve grup, istenirse fotoğraflı) SMS'lerin yanında görünür; Telegram uygulamasına gerek yoktur.
- Başlatıcının içinde büyük bir arama ekranıyla **sesli ve görüntülü aramalar**, kilit ekranının üzerinde de.
- Yıldızlı kişiler için hoparlörde **otomatik yanıt**; bu şekilde açılan görüntülü aramalar kamera kapalı başlar.

### 🆘 Acil durum ve güvenlik
- **SOS düğmesi:** geri sayımdan sonra GPS konumunu içeren bir SMS tüm SOS kişilerine gider (SIM yoksa veya SMS başarısız olursa Telegram ile). Ardından kişiler, biri açana kadar sırayla aranır. Bunun için sessiz mod ve Rahatsız Etmeyin kapatılır.
- **Yardım ulaşmalı:** hiçbir şey gönderilemezse kırmızı bir ekran bunu açıkça söyler ve acil numara için büyük bir düğme sunar (112, Kuzey Amerika'da 911).
- **Düşme algılama** aynı SOS zincirini başlatır.
- **Bakıcıda alarm:** bu başlatıcı bakıcının telefonunda da çalışıyorsa, bilinen bir numaradan SOS mesajı geldiğinde tam ekran yüksek sesli bir alarm çalar.

### 💊 Sağlık ve hareket
- Hapın **fotoğrafıyla ilaç hatırlatıcıları**; bir doz 5 dakika içinde onaylanmazsa SOS kişilerine SMS gider; hap stoku sayılır.
- Ana ekranda **adım sayar**, akıllı saat gerekmez.

### 🌤️ Tavsiyeli hava durumu
- Bir trafik ışığı (yeşil/turuncu/kırmızı) dışarı çıkmanın güvenli olup olmadığını gösterir; sabah, öğle, akşam ve gece için giyim, bahçe ve UV ipuçlarıyla.

---

## 🎮 Aileden uzaktan yardım (SMS ve Telegram)
SOS kişileri internet olmadan bile, hepsi `#` ile başlayan kısa komutlarla uzaktan yardım edebilir (tam liste, İngilizce: [COMMANDS.md](COMMANDS.md)):
- **Sorgulama:** `#WAAR` (konum), `#STATUS` (pil, ses), `#AGENDA_VANDAAG`, `#ZOEK` (telefon bulunması için yüksek sesle çalar) ve daha fazlası. PIN gerekmez.
- **Değiştirme:** ses, Wi-Fi, yazı boyutu, alarmlar, ilaçlar, tam ekran mesaj, `#UPGRADE` (en yeni sürümü kur) ve daha fazlası. Bunlar için başta bakıcının PIN'i gerekir: `#1234 #VEILIG ON`.
- Komutlar bir SOS kişisinden **SMS** ve **Telegram mesajı** olarak çalışır. Yalnızca SOS kişilerine uyulur; telefon numarasının tamamı karşılaştırılır.
- **İngilizce ve Fransızca adlar** da çalışır: `#WAAR` yerine `#WHERE` / `#OÙ`, `#ZOEK` yerine `#FIND` / `#TROUVER`, `#1234 #VEILIG ON` yerine `#1234 #SAFE ON` vb. (tablo: [COMMANDS.md](COMMANDS.md)).
- Yanıtlar **yaşlının telefonunun dilinde** gelir; komutların kendisi her dilde aynıdır.
- Uzaktan bir şey değiştirildiğinde yaşlı her zaman bir bildirim alır ve kimin değiştirdiğini görür.

---

## 🌍 Diller
- **Rusça (varsayılan), Felemenkçe, İngilizce, Fransızca, Almanca, Türkçe ve Arapça**; dil sihirbazın ilk ekranında seçilir (sonra *Ayarlar*'dan değiştirilebilir). Arapça sağdan sola gösterilir.
- Fransızca, Almanca, Türkçe ve Arapça makine destekli çevirilerdir; anadili konuşanların düzeltmeleri memnuniyetle karşılanır, bkz. [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md).
- Hava durumu için yer arama ve sesli okuma seçilen dili izler.

---

## 🛡️ Gizlilik ve izinler
Başlatıcının kendi sunucusu yoktur ve bize hiçbir veri göndermez. Mesajlar doğrudan SMS ile veya Telegram üzerinden gider; güncellemeler GitHub'dan, hava durumu Open-Meteo'dan gelir. Ayrıntılar (İngilizce): [PRIVACY_EN.md](PRIVACY_EN.md).
- **SMS ve telefon:** uzaktan komutlar, SOS mesajları ve aramalar.
- **Konum:** SOS ve `#WAAR` için.
- **Kamera:** ilaç fotoğrafları; Telegram görüntülü aramaları.
- **Mikrofon:** aramalar.
- **Fiziksel etkinlik:** adım sayar.

---

## 🛠️ Teknik ayrıntılar
- **Jetpack Compose** arayüzü, **Room** veritabanı, 7/24 güvenilirlik için **WorkManager** ve ön plan hizmetleri, MVVM.
- **Telegram:** TDLib (mesajlar, arama sinyalleşmesi) ve NTgCalls (WebRTC medyası); bkz. [TELEGRAM.md](TELEGRAM.md).
- **Metinler:** 7 dilde `res/values*/` (kaynakların varsayılanı Felemenkçe); kod, hizmetlerde ve alıcılarda da çalışan `i18n(R.string.key, args)` kullanır.
- **Gereksinimler:** `minSdk 26`, `compileSdk 37`, JDK 17; Gradle wrapper dahildir.

### 🔧 Kaynaktan derleme
```bash
# JDK 17 gerekir (JAVA_HOME ayarlayın)
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Telegram için kendi `telegram.properties` dosyanız gerekir (bkz. [TELEGRAM.md](TELEGRAM.md)); o olmadan uygulama derlenir ama Telegram düğmesi gizlenir. Bazı telefonlar (örneğin SIM kartsız Xiaomi) `adb install`'u engeller: APK'yı telefona kopyalayın ve Dosyalar uygulamasıyla açın.

---

## 📸 Ekran görüntüleri
<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" title="Ana ekran">
  <img src="screenshots/screenshot_sos.jpeg" width="250" title="SOS">
  <img src="screenshots/screenshot_medication.jpeg" width="250" title="İlaç hatırlatıcısı">
</p>
<p align="center">
  <img src="screenshots/screenshot_weather.jpeg" width="250" title="Tavsiyeli hava durumu">
  <img src="screenshots/screenshot_phone.jpeg" width="250" title="Telefon">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" title="Uzaktan yardım">
</p>

---

## 📚 Diğer belgeler
Ayrıntılı kılavuzlar İngilizce, Rusça ve Felemenkçe olarak mevcuttur.

| Belge | English | Русский | Nederlands |
|:---|:---|:---|:---|
| Bakıcı kılavuzu | [DOCS_ADMIN.md](DOCS_ADMIN.md) | [DOCS_ADMIN_RU.md](DOCS_ADMIN_RU.md) | [DOCS_BEHEERDER_NL.md](DOCS_BEHEERDER_NL.md) |
| Uzaktan komutlar | [COMMANDS.md](COMMANDS.md) | [COMMANDS_RU.md](COMMANDS_RU.md) | [COMMANDS_NL.md](COMMANDS_NL.md) |
| Gizlilik politikası | [PRIVACY_EN.md](PRIVACY_EN.md) | [PRIVACY_RU.md](PRIVACY_RU.md) | [PRIVACY.md](PRIVACY.md) |
| Katkıda bulunma | [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md) | [CONTRIBUTING_RU.md](CONTRIBUTING_RU.md) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Davranış kuralları | [CODE_OF_CONDUCT_EN.md](CODE_OF_CONDUCT_EN.md) | [CODE_OF_CONDUCT_RU.md](CODE_OF_CONDUCT_RU.md) | [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) |

## 🙏 Teşekkürler
Senioren Launcher'ı **Amine ([cma58](https://github.com/cma58))** geliştirdi; orijinal uygulama: [cma58/senioren-launcher](https://github.com/cma58/senioren-launcher). Ana ekran, SOS ve düşme algılama, ilaç hatırlatıcıları, hava durumu tavsiyeleri ve ilk SMS uzaktan komutları bu çalışmadan gelir. [Yury](https://github.com/yhurynovich) tarafından sürdürülen bu fork; yedi dil, Telegram mesajları ve aramaları, PIN korumalı uzaktan komutlar ve otomatik güncellemeler ekler. Teşekkürler, Amine!

## ❤️ Destek
Senioren Launcher ücretsizdir ve açık kaynak kalacaktır. Yaşlılar için dijital katılım bir lüks değil, bir haktır.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Kuşakları birleştirmek ve gönül rahatlığı vermek için sevgiyle yapıldı.*
