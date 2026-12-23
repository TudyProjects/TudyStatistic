# TudyStatistic

Paper yerel Dialog API kullanarak oyuncuların para, shard, oynama süresi, öldürme, ölüm ve arkadaş istatistiklerini gösteren profil eklentisi.

## Öne Çıkan Özellikler

- Sandık GUI yerine modern Paper Dialog profil penceresi
- Kendi veya başka bir oyuncunun (`/stats <oyuncu>`) istatistiklerini görüntüleme
- Vault bakiye, TudyShard, TudyFriends ve yerel Minecraft istatistikleri entegrasyonu
- Detaylı istatistik görünümü ve TudySettings ana menü bağlantısı

## Komutlar

| Komut | Türkçe Alias | Açıklama |
| :--- | :--- | :--- |
| `/stats [oyuncu]` | `/istatistik, /istatistikler` | Kendi veya belirtilen oyuncunun istatistik profilini açar |
| `/tudystatistic reload` | `—` | Yapılandırmayı yeniler |

## Yetkiler (Permissions)

| Yetki | Varsayılan | Açıklama |
| :--- | :---: | :--- |
| `tudystatistic.admin` | `op` | Eklenti yapılandırmasını yenileme yetkisi |

## Kurulum

### Gereksinimler
- Paper 26.4.1+ & Java 25
- Vault (opsiyonel)
- TudyFriends (opsiyonel)
- TudyShard (opsiyonel)

### Adımlar
1. En güncel `TudyStatistic-1.0.jar` dosyasını [Releases](https://github.com/TudyProjects/TudyStatistic/releases/latest) sayfasından indirin.
2. İndirdiğiniz `.jar` dosyasını sunucunuzun `plugins/` klasörüne atın.
3. Sunucuyu başlatın; `plugins/TudyStatistic/` altında yapılandırma ve veri dosyaları otomatik oluşturulur.
4. `config.yml` üzerinden ayarları ve isteğe bağlı `auto-update: true` otomatik güncelleme seçeneğini düzenleyin.

---
**Geliştirici:** `tudy314` · **Seri:** [TudyProjects](https://github.com/TudyProjects)
