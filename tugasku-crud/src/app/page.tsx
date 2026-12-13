import Link from "next/link";
import { createTugas, deleteTugas, getTugas, updateTugas } from "./actions";

const DAFTAR_MATKUL = [
  "Praktikum Web",
  "Pemrograman II",
  "Verifikasi dan Validasi Perangkat Lunak",
  "Perancangan Sistem Informasi",
  "Internet of Things",
  "Umum",
];

function formatTanggal(date: Date) {
  return date.toLocaleDateString("id-ID", {
    day: "numeric",
    month: "long",
    year: "numeric",
    timeZone: "UTC",
  });
}

// Tanggal tenggat disimpan sebagai tengah malam UTC, jadi dibandingkan
// dengan tanggal hari ini (UTC) agar konsisten.
function hariIniUTC() {
  const now = new Date();
  return new Date(
    Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()),
  );
}

export default async function HomePage({
  searchParams,
}: {
  searchParams: Promise<{ q?: string | string[] }>;
}) {
  const params = await searchParams;
  const q = (Array.isArray(params.q) ? params.q[0] : params.q) ?? "";

  const daftarTugas = await getTugas(q);
  const hariIni = hariIniUTC();

  return (
    <main className="max-w-2xl mx-auto p-6 space-y-6">
      <header className="space-y-1">
        <h1 className="text-xl font-bold">TugasKu: Daftar Tugas Kuliah</h1>
        <p className="text-xs text-gray-500">
          Next.js + Prisma ORM + Supabase (PostgreSQL) · Mochammad Ibnu Elang
          Dirgantara · 243040005
        </p>
      </header>

      {/* FORMULIR CREATE (TAMBAH TUGAS BARU) */}
      <form action={createTugas} className="space-y-3 border p-4 rounded">
        <h2 className="font-semibold text-sm">Tambah Tugas Baru</h2>
        <input
          name="judul"
          placeholder="Judul tugas..."
          required
          className="w-full border p-2 rounded text-sm"
        />
        <div className="flex flex-col sm:flex-row gap-3">
          <input
            name="mataKuliah"
            list="daftar-matkul"
            placeholder="Mata kuliah..."
            defaultValue="Umum"
            className="flex-1 border p-2 rounded text-sm"
          />
          <input
            type="date"
            name="tenggat"
            required
            className="border p-2 rounded text-sm"
          />
        </div>
        <button
          type="submit"
          className="bg-black text-white px-4 py-2 rounded text-sm"
        >
          Simpan Tugas
        </button>
      </form>

      {/* FORMULIR PENCARIAN (method GET, kata kunci masuk ke ?q=) */}
      <form method="get" className="flex gap-2">
        <input
          name="q"
          defaultValue={q}
          placeholder="Cari judul tugas atau mata kuliah..."
          className="flex-1 border p-2 rounded text-sm"
        />
        <button
          type="submit"
          className="bg-gray-800 text-white px-4 py-2 rounded text-sm"
        >
          Cari
        </button>
        {q && (
          <Link href="/" className="px-3 py-2 text-sm underline text-gray-600">
            Reset
          </Link>
        )}
      </form>

      {/* DAFTAR READ, UPDATE, & DELETE */}
      <section className="space-y-3">
        <h2 className="font-semibold text-sm">
          {q
            ? `Hasil pencarian "${q}" (${daftarTugas.length})`
            : `Daftar Tugas Tersimpan (${daftarTugas.length})`}
        </h2>

        {daftarTugas.length === 0 ? (
          <p className="text-sm text-gray-500">
            {q
              ? "Tidak ada tugas yang cocok dengan kata kunci."
              : "Belum ada tugas di database."}
          </p>
        ) : (
          daftarTugas.map((tugas) => {
            const terlambat = !tugas.selesai && tugas.tenggat < hariIni;

            return (
              <div key={tugas.id} className="border p-4 rounded space-y-2">
                <div className="flex items-center justify-between text-xs">
                  <span className="text-gray-500">
                    Tenggat: {formatTanggal(tugas.tenggat)}
                  </span>
                  {tugas.selesai ? (
                    <span className="bg-green-100 text-green-700 px-2 py-0.5 rounded">
                      Selesai
                    </span>
                  ) : terlambat ? (
                    <span className="bg-red-100 text-red-700 px-2 py-0.5 rounded">
                      Terlambat
                    </span>
                  ) : (
                    <span className="bg-yellow-100 text-yellow-700 px-2 py-0.5 rounded">
                      Belum selesai
                    </span>
                  )}
                </div>

                {/* FORMULIR UPDATE (UBAH TUGAS) */}
                <form action={updateTugas} className="space-y-2">
                  <input type="hidden" name="id" value={tugas.id} />
                  <input
                    name="judul"
                    defaultValue={tugas.judul}
                    required
                    className="w-full font-semibold border-b pb-1 text-sm"
                  />
                  <div className="flex flex-col sm:flex-row gap-2">
                    <input
                      name="mataKuliah"
                      list="daftar-matkul"
                      defaultValue={tugas.mataKuliah}
                      className="flex-1 text-sm border p-2 rounded"
                    />
                    <input
                      type="date"
                      name="tenggat"
                      defaultValue={tugas.tenggat.toISOString().slice(0, 10)}
                      required
                      className="text-sm border p-2 rounded"
                    />
                  </div>
                  <label className="flex items-center gap-2 text-xs">
                    <input
                      type="checkbox"
                      name="selesai"
                      defaultChecked={tugas.selesai}
                    />
                    Tandai selesai
                  </label>
                  <button
                    type="submit"
                    className="bg-blue-600 text-white px-3 py-1 rounded text-xs"
                  >
                    Simpan Perubahan
                  </button>
                </form>

                {/* FORMULIR DELETE (HAPUS TUGAS) */}
                <form action={deleteTugas}>
                  <input type="hidden" name="id" value={tugas.id} />
                  <button
                    type="submit"
                    className="text-red-600 text-xs underline"
                  >
                    Hapus Tugas
                  </button>
                </form>
              </div>
            );
          })
        )}
      </section>

      <datalist id="daftar-matkul">
        {DAFTAR_MATKUL.map((matkul) => (
          <option key={matkul} value={matkul} />
        ))}
      </datalist>
    </main>
  );
}
