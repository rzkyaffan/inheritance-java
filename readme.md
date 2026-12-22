# Inheritance (Pewarisan) dalam Java

![Java](https://img.shields.io/badge/Language-Java-ED8B00?style=flat-square)
![Concept](https://img.shields.io/badge/OOP-Inheritance-007396?style=flat-square)
![Level](https://img.shields.io/badge/Level-Beginner_to_Intermediate-2E8B57?style=flat-square)

Dokumentasi ini membahas konsep **Inheritance** (Pewarisan) dalam pemrograman berorientasi objek (OOP) menggunakan bahasa Java, lengkap dengan struktur hierarki, aturan sintaks, serta implementasi kode.

---

## Daftar Isi

1. [Pengertian Dasar](#1-pengertian-dasar)
2. [Sintaks dan Kata Kunci](#2-sintaks-dan-kata-kunci)
3. [Jenis-Jenis Inheritance](#3-jenis-jenis-inheritance)
4. [Method Overriding dan Kata Kunci `super`](#4-method-overriding-dan-kata-kunci-super)
5. [Contoh Implementasi Lengkap](#5-contoh-implementasi-lengkap)
6. [Aturan dan Batasan](#6-aturan-dan-batasan)

---

## 1. Pengertian Dasar

**Inheritance** adalah mekanisme yang memungkinkan sebuah kelas baru (*subclass* atau *child class*) untuk mewarisi atribut (variabel) dan perilaku (*method*) dari kelas yang sudah ada (*superclass* atau *parent class*).

Konsep ini membentuk hubungan **"IS-A"** (adalah sebuah). Sebagai contoh: *Kucing* adalah sebuah *Hewan*, dan *Mobil* adalah sebuah *Kendaraan*.

### Keuntungan Utama
* **Code Reusability** — Menghindari penulisan ulang kode yang sama di berbagai kelas.
* **Maintainability** — Perubahan logika dasar cukup dilakukan di *superclass*.
* **Extensibility** — Memudahkan penambahan fitur spesifik pada *subclass* tanpa merusak *superclass*.

---

## 2. Sintaks dan Kata Kunci

Java menggunakan kata kunci `extends` untuk menyatakan hubungan pewarisan antar kelas.

```java
class Superclass {
    // Atribut dan method induk
}

class Subclass extends Superclass {
    // Atribut dan method tambahan milik anak
}