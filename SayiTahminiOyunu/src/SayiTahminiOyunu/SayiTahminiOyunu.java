package SayiTahminiOyunu;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// -------------------------------------------------------------------
// SINIF 1: App (Başlatıcı Sınıf)
// Sorumluluk: Sadece ayarları almak ve oyunu başlatmak.
// -------------------------------------------------------------------
public class SayiTahminiOyunu {

	public static void main(String[] args) {
		
		Scanner scan = new Scanner(System.in);
		ExecutorService executor = Executors.newSingleThreadExecutor();
		
		// 1. OYUN AYARLARINI ALMA (Rapor Madde 4.6)
		System.out.println("SAYI TAHMİN OYUNUNA HOŞ GELDİNİZ!");
		System.out.println("------------------------------------");
		
		// Rapor Madde 4.1'deki GameConfig sınıfına karşılık geliyor
		OyunAyarlari config = new OyunAyarlari();

		// 1a. Zorluk Seviyesi
		boolean secimYapildi = false;
		while (!secimYapildi) {
			System.out.println("Lütfen oyun aralığını seçiniz:");
			// DEĞİŞTİ: Raporla uyum için aralık 1'den başlıyor (0-100 yerine 1-100)
			System.out.println("1 - Kolay (1-100 arası)"); 
			System.out.println("2 - Zor (1-1000 arası)");
			System.out.print("Seçiminiz (1 veya 2): ");
			
			try {
				// DİKKAT: Buradaki scan.nextInt() ayar içindir, oyun döngüsü için değil.
				// Boşluk/Enter sorununu önlemek için bunu da nextLine() ile değiştirelim.
				String secimInput = scan.nextLine();
				if (secimInput.trim().isEmpty()) {
					System.out.println("HATA! Lütfen SADECE 1 veya 2 sayılarını giriniz.");
					continue;
				}

				try {
					int secim = Integer.parseInt(secimInput.trim());
					
					if (secim == 1) {
						config.maxSayi = 100;
						secimYapildi = true;
					} else if (secim == 2) {
						config.maxSayi = 1000;
						secimYapildi = true;
					} else {
						System.out.println("Geçersiz seçim. Lütfen 1 veya 2 giriniz.");
					}
				} catch (NumberFormatException nfe) {
					System.out.println("HATA! Lütfen SADECE 1 veya 2 sayılarını giriniz.");
				}

			} catch (Exception e) {
				System.out.println("Bir hata oluştu.");
				// scan.nextLine(); // Zaten nextLine() okuduğumuz için gerek kalmadı
			}
		}

		// 1b. Maksimum Deneme Hakkı
		System.out.print("Maksimum deneme hakkı (varsayılan 7)? : ");
		String canGirisi = scan.nextLine();
		try {
			config.can = canGirisi.isEmpty() ? 7 : Integer.parseInt(canGirisi);
		} catch (NumberFormatException e) {
			System.out.println("Geçersiz giriş, varsayılan 7 olarak ayarlandı.");
			config.can = 7;
		}

		// 1c. Süre Limiti Kullanımı
		System.out.print("Süre limiti kullanılsın mı? (e/h, varsayılan e): ");
		String zamanSecim = scan.nextLine().toLowerCase();
		config.zamanLimitiKullan = !zamanSecim.equals("h");

		// 1d. Süre Limiti Saniye
		if (config.zamanLimitiKullan) {
			System.out.print("Tahmin başına saniye (varsayılan 15)? : ");
			String saniyeGirisi = scan.nextLine();
			try {
				config.saniye = saniyeGirisi.isEmpty() ? 15 : Integer.parseInt(saniyeGirisi);
			} catch (NumberFormatException e) {
				System.out.println("Geçersiz giriş, varsayılan 15 olarak ayarlandı.");
				config.saniye = 15;
			}
		}
		
		// 2. OYUNU OLUŞTURMA VE BAŞLATMA
		// Rapor Madde 4.5'teki NumberGuessGame sınıfı
		NumberGuessGame oyun = new NumberGuessGame(config, scan, executor);
		oyun.baslat(); // Main metodu sadece oyunu başlatıyor
		
		// 3. OYUN BİTİŞİ VE KAYNAKLARI TEMİZLEME
		oyun.sonuclariGoster();
		
		scan.close();
		executor.shutdownNow();
	}
}

// -------------------------------------------------------------------
// SINIF 2: OyunAyarlari (Rapor Madde 4.1 - GameConfig)
// Sorumluluk: Oyunun yapılandırma ayarlarını tutmak.
// -------------------------------------------------------------------
class OyunAyarlari {
    int maxSayi = 100;
    int can = 7;
    boolean zamanLimitiKullan = true;
    int saniye = 15;
	
	// Rapor Madde 3: Aralık 1-100 veya 1-1000
	int minSayi = 1; 
}

// -------------------------------------------------------------------
// SINIF 3: Attempt (Rapor Madde 4.3)
// Sorumluluk: Tek bir tahminin değerini ve sonucunu tutmak.
// -------------------------------------------------------------------
class Attempt {
	int guessValue;
	GuessResult result; // HIGH, LOW, CORRECT...
	
	public Attempt(int value, GuessResult result) {
		this.guessValue = value;
		this.result = result;
	}
	
	@Override
	public String toString() {
		// Raporun istediği gibi daha detaylı bir çıktı
		
		// Eğer tahmin geçersizse (örn: -2), sonucu yaz ama sayıyı yazma
		if (result == GuessResult.INVALID_INPUT || result == GuessResult.TIMEOUT || result == GuessResult.INVALID_RANGE) {
			return "[" + result.getAciklama() + "]";
		}
		
		return guessValue + " (" + result.getAciklama() + ")";
	}
}

// YARDIMCI ENUM: Tahmin sonucunu daha net tutmak için.
enum GuessResult {
	HIGH("Çok Yüksek"),
	LOW("Çok Düşük"),
	CORRECT("Doğru"),
	INVALID_RANGE("Aralık Dışı"), // Rapor Madde 7
	INVALID_INPUT("Geçersiz Giriş"), // Rapor Madde 7
	TIMEOUT("Zaman Aşımı");
	
	private final String aciklama;
	GuessResult(String aciklama) { this.aciklama = aciklama; }
	public String getAciklama() { return aciklama; }
}


// -------------------------------------------------------------------
// SINIF 4: NumberGuessGame (Rapor Madde 4.5)
// Sorumluluk: Tüm oyun mantığını, döngüsünü ve durumunu yönetmek.
// -------------------------------------------------------------------
class NumberGuessGame {
	
	// Alanlar (Rapor Madde 4.5)
    private OyunAyarlari config;
	private int secretNumber;
	private int remainingAttempts;
	private List<Attempt> attempts;
	private boolean isGameOver;
	private boolean isWon;
	
	// Girdi/Çıktı için gerekli yardımcılar
	private Scanner scanner;
	private ExecutorService executor;

    // Kurucu Metot (Constructor)
    public NumberGuessGame(OyunAyarlari config, Scanner scanner, ExecutorService executor) {
        this.config = config;
		this.scanner = scanner;
		this.executor = executor;
		
		// Kalan hakları ayarla
		this.remainingAttempts = config.can;
		
		// Listeyi başlat
		this.attempts = new ArrayList<>();
		
		// Durumları ayarla
		this.isGameOver = false;
		this.isWon = false;
		
		// Gizli sayıyı üret (Rapor Madde 4.2)
        Random rand = new Random();
        this.secretNumber = rand.nextInt(config.maxSayi) + config.minSayi; 
    }
	
	/**
	 * Ana oyun döngüsünü başlatır ve yönetir.
	 */
	public void baslat() {
		System.out.println("------------------------------------");
		System.out.println("Oyun Başlıyor! " + config.minSayi + "-" + config.maxSayi + " arasında bir sayı tuttum.");
		System.out.println("Toplam " + remainingAttempts + " hakkınız var.");
		System.out.println("------------------------------------");
		
		// 6. OYUN DÖNGÜSÜ (Artık 'main' içinde değil)
		while(remainingAttempts > 0 && !isGameOver) {
			
			// Tahmini al (Zamanlı veya zamansız)
			int tahmin = kullanicidanTahminAl();
			
			// Tahmini değerlendir
			GuessResult sonuc = evaluateGuess(tahmin);
			
			// Sonucu kaydet (Rapor Madde 4.3)
			attempts.add(new Attempt(tahmin, sonuc));
			
			// Kullanıcıya sonucu bildir
			printGuessResult(sonuc);
		}
		
		// Oyun bitti, döngüden çıkıldı.
		this.isGameOver = true;
	}
	
	/**
	 * Kullanıcıdan zaman limitini de dikkate alarak bir tahmin alır.
	 * Hata durumları için özel negatif sayılar döndürür.
	 * (BOŞLUK/ENTER GİRİŞİ DÜZELTİLMİŞTİR)
	 */
	private int kullanicidanTahminAl() {
		if (config.zamanLimitiKullan) {
			System.out.print("Tahmininiz (" + remainingAttempts + " hakkınız kaldı, " + config.saniye + " sn süreniz var): ");
			
			Future<Integer> future = executor.submit(() -> {
				try {
					String inputLine = scanner.nextLine();
					if (inputLine.trim().isEmpty()) {
						return -2; // Hata kodu: Boş giriş
					}
					try {
						return Integer.parseInt(inputLine.trim());
					} catch (NumberFormatException nfe) {
						return -2; // Hata kodu: Sayısal olmayan giriş
					}
				} catch (Exception e) {
					return -1; // Hata kodu: Diğer hatalar
				}
			});

			try {
				return future.get(config.saniye, TimeUnit.SECONDS);
			} catch (TimeoutException e) {
				System.out.println("\nZAMAN AŞIMI! Süreniz doldu (" + config.saniye + " saniye).");
				future.cancel(true); 
				return -1; // Hata kodu: Zaman aşımı
			} catch (Exception e) {
				return -2; // Diğer hatalar
			}
			
		} else {
			// Zaman limitsiz normal giriş
			System.out.print("Tahmininiz (" + remainingAttempts + " hakkınız kaldı): ");
			try {
				String inputLine = scanner.nextLine();
				if (inputLine.trim().isEmpty()) {
					return -2; // Hata kodu: Boş giriş
				}
				try {
					return Integer.parseInt(inputLine.trim());
				} catch (NumberFormatException nfe) {
					return -2; // Hata kodu: Sayısal olmayan giriş
				}
			} catch (Exception e) {
				return -1; // Genel hata
			}
		}
	}
	
	/**
	 * Gelen tahmini değerlendirir, hakları düşürür ve oyun durumunu günceller.
	 * (DEĞİŞTİ: Kullanıcı isteğine göre can azaltma kuralı)
	 */
	private GuessResult evaluateGuess(int tahmin) {
		
		// Durum 1: Zaman aşımı (Haktan Düşer)
		if (tahmin == -1) {
			remainingAttempts--;
			return GuessResult.TIMEOUT;
		}
		// Durum 2: Sayısal olmayan veya Boş giriş (Haktan Düşmez)
		if (tahmin == -2) {
			return GuessResult.INVALID_INPUT;
		}
		
		// Durum 3: Aralık Dışı (Haktan Düşmez - İsteğiniz üzerine değiştirildi)
		if((tahmin < config.minSayi) || (tahmin > config.maxSayi)) {
			// remainingAttempts--; // <-- İSTEĞİNİZ ÜZERİNE CAN AZALTMA KALDIRILDI
			return GuessResult.INVALID_RANGE;
		}
		
		// Durum 4: Geçerli Tahmin (Haktan Düşer)
		remainingAttempts--;
		
		if(tahmin == secretNumber) {
			isGameOver = true;
			isWon = true;
			return GuessResult.CORRECT;
		} else if (tahmin < secretNumber) {
			return GuessResult.LOW;
		} else {
			return GuessResult.HIGH;
		}
	}
	
	/**
	 * Tahmin sonucunu konsola yazdırır.
	 */
	private void printGuessResult(GuessResult sonuc) {
		switch (sonuc) {
			case CORRECT:
				// Kazanma mesajı ana sonuca taşındı
				break;
			case HIGH:
				System.out.println("Yanlış! Tuttuğum sayı tahmininizden DAHA KÜÇÜK. Kalan can: " + remainingAttempts);
				break;
			case LOW:
				System.out.println("Yanlış! Tuttuğum sayı tahmininizden DAHA BÜYÜK. Kalan can: " + remainingAttempts);	
				break;
			case INVALID_RANGE:
				// DEĞİŞTİ: Can azalmadığı için mesaj güncellendi.
				System.out.println("UYARI! Lütfen " + config.minSayi + "-" + config.maxSayi + " arası bir sayı giriniz. Canınız azalmadı.");
				break;
			case INVALID_INPUT:
				// Rapor Madde 7 (Sayısal değil veya Boş)
				System.out.println("HATA! Lütfen SADECE bir sayı değeri giriniz. Canınız azalmadı.");
				break;
			case TIMEOUT:
				// Zaman aşımı (evaluateGuess içinde hak düşürüldü)
				System.out.println("Hakkınız yandı. Kalan can: " + remainingAttempts);
				break;
		}
	}
	
	/**
	 * Oyun bittiğinde çağrılır, final sonucu ve tahmin listesini yazdırır.
	 */
	public void sonuclariGoster() {
		System.out.println("------------------------------------");
		if(isWon) {
			System.out.println("*** TEBRİKLER! " + attempts.size() + ". denemede doğru tahmin! ***");
			System.out.println("Tuttuğum sayı: " + secretNumber);
			System.out.println("Kalan Can : " + remainingAttempts);
		}else {
			System.out.println("--- Başaramadınız :( ---");
			System.out.println("Tuttuğum sayı: " + secretNumber);
		}
		
		System.out.println("------------------------------------");
		System.out.println("Tüm Tahminleriniz:");
		// Rapor Madde 4.3 (Attempt) sayesinde daha detaylı çıktı
		System.out.println(attempts); 
		System.out.println("------------------------------------");
	}
}