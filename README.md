<h1 align="center">LumorsPractice</h1>

<p align="center">
  <a href="https://pumpkinmc.org"><img src="https://pumpkinmc.org/assets/icon.svg" width="96" alt="Pumpkin logo"></a>
</p>

<p align="center">
  Pumpkin sunucuları için Minecraft PvP Practice eklentisi.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.11-4C8C45?style=for-the-badge" alt="Minecraft 1.21.11">
  <a href="https://github.com/Pumpkin-MC/Pumpkin"><img src="https://img.shields.io/badge/Pumpkin-E67E22?style=for-the-badge" alt="Pumpkin"></a>
  <a href="https://github.com/Pumpkin-MC/PatchBukkit"><img src="https://img.shields.io/badge/PatchBukkit-555555?style=for-the-badge" alt="PatchBukkit"></a>
  <img src="https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge" alt="Java 21+ (build)">
</p>

<p align="center">
  <a href="#özellikler">Özellikler</a> &nbsp;•&nbsp;
  <a href="#kurulum">Kurulum</a> &nbsp;•&nbsp;
  <a href="#komutlar">Komutlar</a> &nbsp;•&nbsp;
  <a href="#derleme">Derleme</a> &nbsp;•&nbsp;
  <a href="#credits">Credits</a> &nbsp;•&nbsp;
  <a href="#iletişim">İletişim</a>
</p>

---

## Özellikler

- Düello istekleri ve kit bazlı eşleşme kuyruğu
- FFA, partiler ve turnuvalar
- Arena yönetimi ve maç sonu arena temizliği
- Özel kitler ve kit düzenleyicisi
- İzleyici modu, oyuncu istatistikleri ve sıralamalar
- Özelleştirilebilir skor tabloları

## Kurulum

1. [Pumpkin](https://github.com/Pumpkin-MC/Pumpkin) sunucusunu başlat.
2. [PatchBukkit](https://github.com/Pumpkin-MC/PatchBukkit) dosyasını `plugins/` klasörüne ekle ve sunucuyu yeniden başlat.
3. LumorsPractice JAR dosyasını `plugins/data/patchbukkit/patchbukkit-plugins/` klasörüne yerleştir.
4. Sunucuyu yeniden başlat, kit ve arena ayarlarını yap.
5. Minecraft 1.21.11 istemcileri için [ViaProxy](https://github.com/ViaVersion/ViaProxy) üzerinden bağlan.

<details>
<summary><b>Test edilen sürümler</b></summary>

| Bileşen | Sürüm |
| :--- | :--- |
| Pumpkin | `0.2.2+26.3-26.60` |
| PatchBukkit | Nightly (`0a34297`) |
| ViaProxy | `3.4.13` |
| Minecraft Java | `1.21.11` |

</details>

> [!NOTE]
> Eklenti klasörü ve çalışma zamanı Java gereksinimleri PatchBukkit sürümüne göre değişebilir. Yukarıdaki kurulum test edilen sürümlere göredir.

## Yapılandırma

Ayarlar `LumorsPractice/` klasöründe tutulur:

| Dosya | Açıklama |
| :--- | :--- |
| `config.yml` | Genel ayarlar |
| `scoreboards.yml` | Skor tabloları |
| `ranks.yml` | Rütbeler |

Düello ve kuyruk sistemi için en az bir kit ve uygun bir arena tanımlanmalıdır. PlaceholderAPI ve Citizens entegrasyonları isteğe bağlıdır.

## Komutlar

| Komut | Açıklama |
| :--- | :--- |
| `/duel [oyuncu] [kit]` | Düello menüsü / istek gönderme |
| `/queue [kit]` | Eşleşme kuyruğu |
| `/leave` | Maçtan veya kuyruktan ayrılma |
| `/kit`, `/kiteditor` | Kit işlemleri |
| `/party`, `/pc` | Parti ve parti sohbeti |
| `/spectate`, `/ffa` | İzleyici modu ve FFA |

<details>
<summary><b>Diğer komutlar</b></summary>

| Komut | Açıklama |
| :--- | :--- |
| `/duel accept <oyuncu>` | Düello isteğini kabul etme |
| `/duel deny <oyuncu>` | Düello isteğini reddetme |
| `/arena` | Arena yönetimi |
| `/practice reload` | Ayarları yeniden yükleme |

Yönetim komutları `practice.admin` izni gerektirir.

</details>

## Derleme

JDK 21 veya üzeri ve [Maven](https://maven.apache.org/) gerektirir.

```bash
mvn clean package
```

Çıktı: `target/lumorspractice-1.0.0-recovery.jar`

---

## Credits

| Geliştirici | Rol |
| :--- | :--- |
| `nedeninisorma_` | Developer |
| `ArzoLK` | Developer |

## İletişim

<img src="https://img.shields.io/badge/Discord-nedeninisorma__-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord: nedeninisorma_">

---

<p align="center">
  <a href="https://pumpkinmc.org">Pumpkin</a> &nbsp;•&nbsp;
  <a href="https://github.com/Pumpkin-MC/PatchBukkit">PatchBukkit</a> &nbsp;•&nbsp;
  <a href="https://github.com/ViaVersion/ViaProxy">ViaProxy</a>
</p>
