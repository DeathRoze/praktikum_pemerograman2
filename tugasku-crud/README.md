# TugasKu: Daftar Tugas Kuliah (Next.js + Prisma + Supabase)

Tugas Terstruktur Praktikum Web, Modul 5 (Integrasi Database ORM & CRUD).
Mochammad Ibnu Elang Dirgantara, NPM 243040005.

## Fitur
- Model `Tugas` dengan 6 kolom: `id` (Int), `judul` (String), `mataKuliah` (String),
  `tenggat` (DateTime), `selesai` (Boolean), `createdAt` (DateTime)
- CRUD lengkap lewat Server Actions (`src/app/actions.ts`)
- Pencarian kata kunci pada judul / mata kuliah memakai `contains` (`mode: "insensitive"`)
- Validasi input kosong dan tanggal tidak valid; `revalidatePath("/")` setelah setiap perubahan

## Menjalankan
1. `npm install`
2. Salin `.env.example` menjadi `.env`, isi `[PROJECT-REF]` dan `[PASSWORD]` dari Supabase
   (`DATABASE_URL` port 6543 + `?pgbouncer=true`, `DIRECT_URL` port 5432 tanpa parameter).
3. `npx prisma db push` lalu cek tabel `Tugas` di Table Editor Supabase
4. `npm run dev`, buka http://localhost:3000

File `.env` tidak boleh ikut ke GitHub (sudah diabaikan oleh `.gitignore`).
