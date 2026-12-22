# Inheritance (Pewarisan) dalam Java

![Java](https://img.shields.io/badge/Language-Java_17+-ED8B00?style=flat-square)
![Concept](https://img.shields.io/badge/OOP-Inheritance-007396?style=flat-square)
![Scope](https://img.shields.io/badge/Scope-Complete_Technical_Guide-2E8B57?style=flat-square)

Dokumentasi teknis menyeluruh mengenai konsep **Inheritance** (Pewarisan) dalam pemrograman berorientasi objek (OOP) menggunakan bahasa Java. Dokumen ini mencakup fundamental, mekanisme memori dan kompilator, jebakan klasik (*pitfalls*), prinsip desain OOP, hingga fitur Java modern seperti **Sealed Classes** dan **Records**.

---

## Daftar Isi

1. [Konsep Dasar dan Relasi IS-A](#1-konsep-dasar-dan-relasi-is-a)
2. [Sintaks dan Kata Kunci Utama](#2-sintaks-dan-kata-kunci-utama)
3. [Hierarki dan Jenis-Jenis Inheritance](#3-hierarki-dan-jenis-jenis-inheritance)
4. [Multiple Inheritance dan Solusi Diamond Problem](#4-multiple-inheritance-dan-solusi-diamond-problem)
5. [Alur Inisialisasi Lengkap (Static, Instance, dan Constructor Chaining)](#5-alur-inisialisasi-lengkap-static-instance-dan-constructor-chaining)
6. [Method Overriding, Overloading, Method Hiding, dan Field Hiding](#6-method-overriding-overloading-method-hiding-dan-field-hiding)
7. [Covariant Return Type dan Aturan Exception pada Overriding](#7-covariant-return-type-dan-aturan-exception-pada-overriding)
8. [Access Modifier dalam Inheritance](#8-access-modifier-dalam-inheritance)
9. [Kata Kunci `final`, `abstract`, dan `sealed` (Java 17+)](#9-kata-kunci-final-abstract-dan-sealed-java-17)
10. [Class `java.lang.Object` dan Jebakan `equals()` / `hashCode()`](#10-class-javalangobject-dan-jebakan-equals--hashcode)
11. [Record Class dalam Konteks Inheritance](#11-record-class-dalam-konteks-inheritance)
12. [Polymorphism, Upcasting, Downcasting, dan Pattern Matching `instanceof`](#12-polymorphism-upcasting-downcasting-dan-pattern-matching-instanceof)
13. [Jebakan Klasik: Memanggil Overridable Method di Dalam Konstruktor](#13-jebakan-klasik-memanggil-overridable-method-di-dalam-konstruktor)
14. [Liskov Substitution Principle (LSP) dan Studi Kasus Pelanggaran](#14-liskov-substitution-principle-lsp-dan-studi-kasus-pelanggaran)
15. [Studi Kasus Lengkap (Multilevel dan Hierarchical)](#15-studi-kasus-lengkap-multilevel-dan-hierarchical)
16. [Inheritance vs Composition dan Cara Refactor](#16-inheritance-vs-composition-dan-cara-refactor)
17. [Cara Menjalankan Kode](#17-cara-menjalankan-kode)

---

## 1. Konsep Dasar dan Relasi IS-A

**Inheritance** adalah mekanisme OOP di mana sebuah kelas baru (*subclass* atau *child class*) memperoleh atribut dan *method* dari kelas yang sudah ada (*superclass* atau *parent class*).

Hubungan ini membentuk relasi **IS-A** (adalah sebuah):
* `Manager` **IS-A** `Pegawai`
* `MobilListrik` **IS-A** `Mobil` **IS-A** `Kendaraan`

Jika sebuah objek tidak memenuhi hubungan IS-A (contoh: `Mobil` memiliki `Mesin`), maka jangan gunakan *Inheritance*. Gunakan **Composition** (relasi **HAS-A**).

### Manfaat Teknis
* **Code Reusability**: Menghilangkan duplikasi kode lintas kelas yang memiliki karakteristik serupa.
* **Runtime Polymorphism**: Memungkinkan kode klien berinteraksi dengan tipe abstrak/induk sementara perilaku aktual ditentukan saat program berjalan.
* **Hierarki Terstruktur**: Memodelkan domain masalah secara logis dari konsep umum (*generalization*) ke konsep khusus (*specialization*).

---

## 2. Sintaks dan Kata Kunci Utama

```java
class Superclass {
    // Anggota kelas induk
}

class Subclass extends Superclass {
    // Anggota tambahan kelas anak
}
```

| Kata Kunci / Istilah | Fungsi Teknis |
| :--- | :--- |
| `extends` | Menyatakan bahwa sebuah kelas mewarisi kelas lain, atau satu *interface* mewarisi *interface* lain. |
| `implements` | Menyatakan bahwa sebuah kelas mengimplementasikan kontrak dari satu atau lebih *interface*. |
| `super` | Merujuk langsung pada konstruktor, atribut, atau *method* milik *superclass* terdekat. |
| `this` | Merujuk pada *instance* kelas saat ini. |
| `@Override` | Anotasi untuk memverifikasi saat kompilasi bahwa *method* benar-benar menimpa *method* milik *superclass*. |
| `sealed` / `permits` | Membatasi kelas mana saja yang diizinkan mewarisi sebuah kelas atau *interface* (Java 17+). |

---

## 3. Hierarki dan Jenis-Jenis Inheritance

```text
  [ 1. Single ]       [ 2. Multilevel ]      [ 3. Hierarchical ]

   +--------+            +--------+              +--------+
   | ClassA |            | ClassA |              | ClassA |
   +--------+            +--------+              +--------+
        ^                     ^                     ^  ^
        |                     |                     |  |
   +--------+            +--------+           +-----+  +-----+
   | ClassB |            | ClassB |           |              |
   +--------+            +--------+       +--------+     +--------+
                              ^           | ClassB |     | ClassC |
                              |           +--------+     +--------+
                         +--------+
                         | ClassC |
                         +--------+
```

1. **Single Inheritance**: Satu *subclass* mewarisi tepat satu *superclass*.
2. **Multilevel Inheritance**: Pewarisan berantai. `ClassC` mewarisi `ClassB`, dan `ClassB` mewarisi `ClassA`.
3. **Hierarchical Inheritance**: Satu *superclass* diwarisi oleh beberapa *subclass* sekaligus.
4. **Hybrid Inheritance**: Kombinasi dari beberapa jenis pewarisan di atas (di Java hanya bisa dicapai penuh menggunakan *interface*).

---

## 4. Multiple Inheritance dan Solusi Diamond Problem

Java **tidak mengizinkan** sebuah kelas melakukan `extends` pada lebih dari satu kelas (`class C extends A, B` akan menyebabkan *compile error*). Alasannya adalah **Diamond Problem**:

```text
          +---------+
          | Class A |  (punya method tampil())
          +---------+
             ^   ^
             |   |
    +--------+   +--------+
    | Class B |   | Class C |  (keduanya override tampil())
    +---------+   +--------+
         ^           ^
         |           |
         +-----------+
               |
          +---------+
          | Class D |  --> Ambigu: tampil() milik B atau C yang dipanggil?
          +---------+
```

### Solusi Menggunakan Interface (Java 8+)

Jika dua *interface* memiliki `default method` dengan nama yang sama, kelas yang mengimplementasikannya **wajib** melakukan *override* dan menentukan sendiri versi mana yang dipanggil.

```java
interface B {
    default void tampil() {
        System.out.println("Dari Interface B");
    }
}

interface C {
    default void tampil() {
        System.out.println("Dari Interface C");
    }
}

class D implements B, C {
    @Override
    public void tampil() {
        B.super.tampil(); // Memilih secara eksplisit milik B
    }
}
```

---

## 5. Alur Inisialisasi Lengkap (Static, Instance, dan Constructor Chaining)

Konstruktor **tidak diwariskan**. Setiap kali objek *subclass* dibuat, Java menjalankan inisialisasi dengan urutan yang ketat dari *superclass* ke *subclass*.

Urutan eksekusi lengkap:
1. `static` block milik *superclass* (dieksekusi sekali saat kelas dimuat ke JVM).
2. `static` block milik *subclass* (dieksekusi sekali saat kelas dimuat ke JVM).
3. *Instance initializer block* `{}` milik *superclass*.
4. Konstruktor milik *superclass* (melalui `super(...)`).
5. *Instance initializer block* `{}` milik *subclass*.
6. Konstruktor milik *subclass*.

```java
class Induk {
    static {
        System.out.println("1. Static block Induk");
    }

    {
        System.out.println("3. Instance block Induk");
    }

    Induk() {
        System.out.println("4. Konstruktor Induk");
    }
}

class Anak extends Induk {
    static {
        System.out.println("2. Static block Anak");
    }

    {
        System.out.println("5. Instance block Anak");
    }

    Anak() {
        super(); // Wajib di baris pertama (disisipkan otomatis jika kosong)
        System.out.println("6. Konstruktor Anak");
    }
}

public class DemoInisialisasi {
    public static void main(String[] args) {
        new Anak();
        System.out.println("--- Instansiasi Kedua ---");
        new Anak();
    }
}
```

**Output:**
```text
1. Static block Induk
2. Static block Anak
3. Instance block Induk
4. Konstruktor Induk
5. Instance block Anak
6. Konstruktor Anak
--- Instansiasi Kedua ---
3. Instance block Induk
4. Konstruktor Induk
5. Instance block Anak
6. Konstruktor Anak
```

---

## 6. Method Overriding, Overloading, Method Hiding, dan Field Hiding

### Perbandingan Method

| Aspek | Method Overriding | Method Overloading | Method Hiding |
| :--- | :--- | :--- | :--- |
| **Lokasi** | Antar *superclass* dan *subclass* | Di kelas yang sama / diwarisi | Antar *superclass* dan *subclass* |
| **Kata Kunci `static`** | Tidak boleh `static` | Bebas (`static` / non-`static`) | Keduanya **wajib** `static` |
| **Parameter** | Harus **identik** | Harus **berbeda** (jumlah/tipe) | Harus **identik** |
| **Return Type** | Sama atau *covariant* | Bebas | Sama atau *covariant* |
| **Access Modifier** | Tidak boleh lebih ketat dari induk | Bebas | Tidak boleh lebih ketat dari induk |
| **Waktu Penentuan** | *Runtime* (Dynamic Binding) | *Compile-time* (Static Binding) | *Compile-time* (Static Binding) |

### Jebakan: Field Hiding (Variable Shadowing)

Di Java, **field/variabel tidak pernah di-override**. Jika *subclass* mendeklarasikan variabel dengan nama yang sama persis dengan *superclass*, variabel induk hanya **disembunyikan** (*hidden*). Akses variabel ditentukan oleh **tipe referensi** (saat *compile-time*), bukan tipe objek aktual (saat *runtime*).

```java
class Induk {
    String nama = "Variabel Induk";

    void cetak() {
        System.out.println("Method Induk");
    }
}

class Anak extends Induk {
    String nama = "Variabel Anak";

    @Override
    void cetak() {
        System.out.println("Method Anak");
    }
}

public class DemoFieldHiding {
    public static void main(String[] args) {
        Induk obj = new Anak();
        System.out.println(obj.nama); // Output: Variabel Induk (Compile-time)
        obj.cetak();                  // Output: Method Anak (Runtime)
        System.out.println(((Anak) obj).nama); // Output: Variabel Anak
    }
}
```

---

## 7. Covariant Return Type dan Aturan Exception pada Overriding

### A. Covariant Return Type
Sejak Java 5, *method* yang di-*override* boleh mengembalikan tipe data yang **lebih spesifik** (*subclass* dari tipe kembalian milik *superclass*).

```java
class Hewan {}
class Kucing extends Hewan {}

class Peternak {
    public Hewan adopsi() {
        return new Hewan();
    }
}

class PeternakKucing extends Peternak {
    @Override
    public Kucing adopsi() { // Valid: Kucing adalah subtype dari Hewan
        return new Kucing();
    }
}
```

### B. Aturan Exception
* **Checked Exception**: *Method* di *subclass* **tidak boleh** melempar *checked exception* yang baru atau lebih luas daripada yang dideklarasikan *superclass*. Ia boleh melempar exception yang sama, lebih spesifik, atau tidak melempar sama sekali.
* **Unchecked Exception (`RuntimeException`)**: Tidak ada batasan. *Subclass* bebas melempar *unchecked exception* apa pun.

```java
import java.io.FileNotFoundException;
import java.io.IOException;

class FileReaderBase {
    public void baca() throws IOException {}
}

class CustomReader extends FileReaderBase {
    @Override
    public void baca() throws FileNotFoundException {} // Valid: lebih spesifik

    // public void baca() throws Exception {} // ERROR: lebih luas dari IOException
}
```

---

## 8. Access Modifier dalam Inheritance

| Modifier | Kelas Sama | Package Sama | Subclass (Beda Package) | Semua Kelas |
| :--- | :---: | :---: | :---: | :---: |
| `public` | Ya | Ya | Ya | Ya |
| `protected` | Ya | Ya | Ya | Tidak |
| *default* (tanpa modifier) | Ya | Ya | Tidak | Tidak |
| `private` | Ya | Tidak | Tidak | Tidak |

*Catatan Memori:* Anggota `private` tetap dialokasikan di memori objek *subclass*, namun tidak dapat diakses secara langsung dari *subclass*. Akses hanya dapat dilakukan melalui *method* `public` atau `protected` (*getter/setter*) yang disediakan oleh *superclass*.

---

## 9. Kata Kunci `final`, `abstract`, dan `sealed` (Java 17+)

### A. `final`
* **`final class`**: Tidak dapat diwarisi (*extends*). Contoh: `java.lang.String`, `java.lang.Math`.
* **`final method`**: Dapat diwarisi, tetapi **tidak dapat** di-*override* oleh *subclass*.
* **`final variable`**: Nilai tidak dapat diubah setelah diinisialisasi.

### B. `abstract`
* **`abstract class`**: Tidak dapat diinstansiasi secara langsung (`new NamaKelas()` dilarang) dan dirancang khusus sebagai *superclass*.
* **`abstract method`**: Method tanpa isi (*body*) yang **wajib** diimplementasikan oleh *subclass* konkret pertama yang mewarisinya.

### C. `sealed` (Java 17+)
Sebelum Java 17, pilihan desainer kelas hanya dua ekstrem: terbuka bebas untuk diwarisi siapa saja, atau dikunci mati dengan `final`. **Sealed Classes** memungkinkan kontrol penuh atas kelas mana saja yang boleh menjadi *subclass*.

Kelas yang tercantum di klausa `permits` **wajib** memiliki salah satu modifier berikut:
* `final`: Tidak boleh diwarisi lagi.
* `sealed`: Terus membatasi *subclass*-nya sendiri.
* `non-sealed`: Membuka kembali hierarki agar dapat diwarisi secara bebas oleh kelas lain.

```java
public sealed abstract class MetodePembayaran
    permits KartuKredit, TransferBank, EWallet {
}

final class KartuKredit extends MetodePembayaran {
    // Tidak bisa diperluas lagi
}

sealed class TransferBank extends MetodePembayaran
    permits TransferVirtualAccount {
    // Hanya mengizinkan TransferVirtualAccount
}

final class TransferVirtualAccount extends TransferBank {}

non-sealed class EWallet extends MetodePembayaran {
    // Terbuka kembali untuk di-extends oleh kelas apa pun
}
```

---

## 10. Class `java.lang.Object` dan Jebakan `equals()` / `hashCode()`

Setiap kelas di Java secara implisit mewarisi `java.lang.Object`. Beberapa *method* utama yang diwarisi: `toString()`, `equals(Object obj)`, `hashCode()`, dan `getClass()`.

### Jebakan Simetri pada `equals()` dalam Inheritance

Kontrak `equals()` mewajibkan sifat **simetri**: `a.equals(b)` harus selalu sama dengan `b.equals(a)`. Jika *subclass* menambahkan field baru dan menggunakan `instanceof` pada `equals()`, sifat simetri akan **rusak**.

```java
import java.util.Objects;

class Titik {
    protected int x, y;

    Titik(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Titik titik = (Titik) o;
        return x == titik.x && y == titik.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}

class TitikBerwarna extends Titik {
    private String warna;

    TitikBerwarna(int x, int y, String warna) {
        super(x, y);
        this.warna = warna;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TitikBerwarna that = (TitikBerwarna) o;
        return Objects.equals(warna, that.warna);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), warna);
    }
}
```

Menggunakan `getClass() != o.getClass()` menjamin bahwa `Titik` tidak akan pernah dianggap sama dengan `TitikBerwarna`, sehingga kontrak simetri tetap terjaga.

---

## 11. Record Class dalam Konteks Inheritance

Sejak Java 16, `record` hadir untuk membuat kelas data *immutable* secara ringkas. Aturan pewarisan untuk `record`:
* `record` secara implisit bersifat **`final`**, sehingga **tidak bisa di-`extends`** oleh kelas lain.
* `record` secara implisit sudah mewarisi **`java.lang.Record`**, sehingga **tidak bisa melakukan `extends`** pada kelas lain.
* `record` **tetap boleh** melakukan `implements` pada satu atau lebih *interface* (termasuk *sealed interface*).

```java
public sealed interface ResponsApi permits Sukses, Gagal {}

public record Sukses(String data) implements ResponsApi {}
public record Gagal(int kode, String pesan) implements ResponsApi {}
```

---

## 12. Polymorphism, Upcasting, Downcasting, dan Pattern Matching `instanceof`

* **Upcasting**: Menyimpan objek *subclass* ke dalam referensi *superclass*. Otomatis dan selalu aman.
* **Downcasting**: Mengembalikan referensi *superclass* ke tipe *subclass* aslinya. Berisiko memicu `ClassCastException` jika tipe aktual tidak cocok.

### Cara Lama vs Cara Modern (Java 16+ Pattern Matching)

```java
Kendaraan k = new Mobil("Toyota", 2025, 4); // Upcasting

// Cara lama (sebelum Java 16)
if (k instanceof Mobil) {
    Mobil m = (Mobil) k; // Downcasting manual
    m.bukaBagasi();
}

// Cara modern (Java 16+ Pattern Matching for instanceof)
if (k instanceof Mobil m) {
    m.bukaBagasi(); // Variabel m langsung tersedia tanpa casting manual
}
```

---

## 13. Jebakan Klasik: Memanggil Overridable Method di Dalam Konstruktor

**Aturan Emas:** Jangan pernah memanggil *method* yang bisa di-*override* (non-`final`, non-`private`, non-`static`) di dalam konstruktor *superclass*.

Alasan: Saat konstruktor *superclass* berjalan, field milik *subclass* **belum diinisialisasi** (masih bernilai *default*: `null`, `0`, atau `false`).

```java
class Base {
    Base() {
        tampilkan(); // BAHAYA: Memanggil versi subclass sebelum subclass siap
    }

    void tampilkan() {
        System.out.println("Base");
    }
}

class Derived extends Base {
    private String pesan = "Halo Dunia";

    Derived() {
        super();
    }

    @Override
    void tampilkan() {
        System.out.println("Panjang pesan: " + pesan.length());
    }
}

public class DemoBugKonstruktor {
    public static void main(String[] args) {
        new Derived(); // Melempar NullPointerException
    }
}
```

**Solusi:** Jadikan *method* yang dipanggil di dalam konstruktor bersifat `private` atau `final`.

---

## 14. Liskov Substitution Principle (LSP) dan Studi Kasus Pelanggaran

**Liskov Substitution Principle (LSP)** menyatakan bahwa objek dari *subclass* harus dapat menggantikan objek dari *superclass* tanpa merusak kebenaran logika program.

### Pelanggaran Klasik: `Square extends Rectangle`

Secara matematis persegi adalah persegi panjang, tetapi secara perilaku OOP (jika bersifat *mutable*), pewarisan ini melanggar kontrak `Rectangle`.

```java
class Rectangle {
    protected int width, height;

    public void setWidth(int width) { this.width = width; }
    public void setHeight(int height) { this.height = height; }
    public int getArea() { return width * height; }
}

class Square extends Rectangle {
    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        super.setHeight(width); // Efek samping tak terduga
    }

    @Override
    public void setHeight(int height) {
        super.setWidth(height);
        super.setHeight(height); // Efek samping tak terduga
    }
}

public class DemoLSP {
    public static void main(String[] args) {
        Rectangle r = new Square();
        r.setWidth(5);
        r.setHeight(10);
        // Ekspektasi pengguna Rectangle: 5 * 10 = 50
        // Hasil aktual karena Square:    10 * 10 = 100 (RUSAK)
        System.out.println("Luas: " + r.getArea());
    }
}
```

**Solusi:** Jangan paksakan hubungan `Square extends Rectangle`. Buat keduanya sama-sama mengimplementasikan *interface* `Shape` dengan *method* `getArea()`.

---

## 15. Studi Kasus Lengkap (Multilevel dan Hierarchical)

Simulasi hierarki sistem kendaraan: `Kendaraan` (Abstract) -> `KendaraanDarat` -> `Mobil` & `Motor`.

```text
           <<abstract>>
          +------------+
          |  Kendaraan |
          +------------+
                ^
                |
         +--------------+
         |KendaraanDarat|
         +--------------+
             ^      ^
             |      |
        +-------+ +-------+
        | Mobil | | Motor |
        +-------+ +-------+
```

### `Kendaraan.java`
```java
public abstract class Kendaraan {
    protected String merek;
    protected int tahun;

    public Kendaraan(String merek, int tahun) {
        this.merek = merek;
        this.tahun = tahun;
    }

    public abstract void bergerak();

    public void tampilkanInfo() {
        System.out.println("Merek: " + merek + " | Tahun: " + tahun);
    }
}
```

### `KendaraanDarat.java`
```java
public abstract class KendaraanDarat extends Kendaraan {
    protected int jumlahRoda;

    public KendaraanDarat(String merek, int tahun, int jumlahRoda) {
        super(merek, tahun);
        this.jumlahRoda = jumlahRoda;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Jumlah Roda: " + jumlahRoda);
    }
}
```

### `Mobil.java`
```java
public class Mobil extends KendaraanDarat {
    private int jumlahPintu;

    public Mobil(String merek, int tahun, int jumlahPintu) {
        super(merek, tahun, 4);
        this.jumlahPintu = jumlahPintu;
    }

    @Override
    public void bergerak() {
        System.out.println("Mobil " + merek + " melaju di jalan raya.");
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Tipe: Mobil | Pintu: " + jumlahPintu);
    }

    public void bukaBagasi() {
        System.out.println("Bagasi mobil " + merek + " dibuka.");
    }
}
```

### `Motor.java`
```java
public class Motor extends KendaraanDarat {
    private boolean koplingManual;

    public Motor(String merek, int tahun, boolean koplingManual) {
        super(merek, tahun, 2);
        this.koplingManual = koplingManual;
    }

    @Override
    public void bergerak() {
        System.out.println("Motor " + merek + " melaju lincah.");
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Tipe: Motor | Kopling Manual: " + koplingManual);
    }
}
```

### `Main.java`
```java
public class Main {
    public static void main(String[] args) {
        Kendaraan[] garasi = {
            new Mobil("Toyota", 2025, 4),
            new Motor("Honda", 2024, true)
        };

        for (Kendaraan k : garasi) {
            k.tampilkanInfo();
            k.bergerak();

            if (k instanceof Mobil m) { // Pattern Matching Java 16+
                m.bukaBagasi();
            }
            System.out.println("----------------------------------------");
        }
    }
}
```

### Output Program
```text
Merek: Toyota | Tahun: 2025
Jumlah Roda: 4
Tipe: Mobil | Pintu: 4
Mobil Toyota melaju di jalan raya.
Bagasi mobil Toyota dibuka.
----------------------------------------
Merek: Honda | Tahun: 2024
Jumlah Roda: 2
Tipe: Motor | Kopling Manual: true
Motor Honda melaju lincah.
----------------------------------------
```

---

## 16. Inheritance vs Composition dan Cara Refactor

Prinsip desain OOP modern merekomendasikan: **"Favor Composition over Inheritance"**.

| Pertimbangan | Inheritance (IS-A) | Composition (HAS-A) |
| :--- | :--- | :--- |
| **Keterikatan (*Coupling*)** | Ketat (*Tightly Coupled*). Perubahan di induk berdampak langsung ke anak. | Longgar (*Loosely Coupled*). Komponen dapat diganti saat *runtime*. |
| **Fleksibilitas** | Statis (ditentukan saat kompilasi). | Dinamis (objek komponen bisa disuntikkan via konstruktor). |
| **Kapan Digunakan** | Saat hubungan benar-benar *IS-A*, memenuhi LSP, dan butuh *polymorphism* hierarkis. | Saat sebuah kelas hanya membutuhkan sebagian fungsionalitas atau perilaku yang bisa berubah-ubah. |

### Contoh Refactor dari Inheritance ke Composition

**Pendekatan Kaku (Inheritance):** Jika `Mobil` mewarisi `MesinBensin`, maka `Mobil` tidak akan pernah bisa menggunakan `MesinListrik` tanpa membuat hierarki kelas baru yang rumit.

```java
// KURANG FLEKSIBEL: Mobil terikat mati ke MesinBensin
class MesinBensin {
    void nyalakan() {
        System.out.println("Mesin bensin menyala.");
    }
}

class MobilBuruk extends MesinBensin {
    void jalan() {
        nyalakan();
        System.out.println("Mobil berjalan.");
    }
}
```

**Pendekatan Fleksibel (Composition + Interface):**

```java
// FLEKSIBEL: Mesin dijadikan kontrak Interface yang disuntikkan ke Mobil
interface Mesin {
    void nyalakan();
}

class MesinBensinImpl implements Mesin {
    @Override
    public void nyalakan() {
        System.out.println("Mesin bensin menyala.");
    }
}

class MesinListrikImpl implements Mesin {
    @Override
    public void nyalakan() {
        System.out.println("Motor listrik aktif tanpa suara.");
    }
}

class MobilBaik {
    private final Mesin mesin; // Relasi HAS-A

    public MobilBaik(Mesin mesin) {
        this.mesin = mesin;
    }

    public void jalan() {
        mesin.nyalakan();
        System.out.println("Mobil berjalan.");
    }
}
```

---

## 17. Cara Menjalankan Kode

Pastikan JDK 17 atau versi lebih baru sudah terpasang pada sistem, lalu simpan file `.java` di dalam satu direktori yang sama.

```bash
# Cek versi Java
java -version

# Kompilasi seluruh file Java
javac *.java

# Jalankan kelas utama
java Main
```

---

## Referensi

* [Oracle Java Tutorials - Inheritance](https://docs.oracle.com/javase/tutorial/java/IandI/subclasses.html)
* [Oracle Java Language Specification (SE 21) - Classes](https://docs.oracle.com/javase/specs/jls/se21/html/jls-8.html)
* [JEP 409 - Sealed Classes](https://openjdk.org/jeps/409)
* [JEP 395 - Records](https://openjdk.org/jeps/395)
* [JEP 394 - Pattern Matching for instanceof](https://openjdk.org/jeps/394)