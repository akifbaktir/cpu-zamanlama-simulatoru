# CPU Zamanlama (Scheduling) Simülatörü

Bu proje, **UYB207 – İşletim Sistemleri** dersi final projesi kapsamında Java dili kullanılarak geliştirilmiş konsol tabanlı bir CPU zamanlama simülatörüdür. Kullanıcıdan alınan süreç (process) verileri üzerinden temel zamanlama algoritmalarını çalıştırarak Gantt şeması ve performans metriklerini hesaplar.

## Özellikler

- Kullanıcı tanımlı süreç sayısı, varış zamanı (*Arrival Time*) ve çalışma süresi (*Burst Time*) girişi
- Desteklenen algoritmalar:
  - **FCFS** (*First Come First Served*)
  - **SJF** (*Shortest Job First – Non-Preemptive*)
  - **Round Robin** (*Time Quantum* destekli)
- Her algoritma için otomatik:
  - Konsol üzerinde **Gantt Şeması** çıktısı
  - Süreç bazlı **Bekleme Süresi (WT)** ve **Dönüş Süresi (TAT)** tablosu
  - **Ortalama Bekleme Süresi (Avg WT)** ve **Ortalama Dönüş Süresi (Avg TAT)** hesabı

## Kullanılan Teknolojiler

- **Dil:** Java
- **Geliştirme Ortamı:** Eclipse IDE

## Nasıl Çalıştırılır?

1. Projeyi bilgisayarınıza indirin veya klonlayın:
   ```bash
   git clone [https://github.com/akifbaktir/cpu-zamanlama-simulatoru.git](https://github.com/akifbaktir/cpu-zamanlama-simulatoru.git)
