"use server";

import { prisma } from "@/lib/prisma";
import { revalidatePath } from "next/cache";

// Mengubah teks "YYYY-MM-DD" dari <input type="date"> menjadi Date (UTC).
// Mengembalikan null jika format tidak valid.
function parseTenggat(value: FormDataEntryValue | null): Date | null {
  const text = String(value ?? "").trim();
  if (!/^\d{4}-\d{2}-\d{2}$/.test(text)) return null;

  const date = new Date(`${text}T00:00:00.000Z`);
  return Number.isNaN(date.getTime()) ? null : date;
}

// 1. READ (+ PENCARIAN): ambil tugas, urut dari tenggat terdekat.
//    Jika ada kata kunci, cari pada judul ATAU mata kuliah memakai contains.
export async function getTugas(keyword?: string) {
  const q = (keyword ?? "").trim();

  return await prisma.tugas.findMany({
    where: q
      ? {
          OR: [
            { judul: { contains: q, mode: "insensitive" } },
            { mataKuliah: { contains: q, mode: "insensitive" } },
          ],
        }
      : undefined,
    orderBy: [{ selesai: "asc" }, { tenggat: "asc" }],
  });
}

// 2. CREATE: simpan tugas baru ke tabel Tugas
export async function createTugas(formData: FormData) {
  const judul = String(formData.get("judul") ?? "").trim();
  const mataKuliah = String(formData.get("mataKuliah") ?? "").trim() || "Umum";
  const tenggat = parseTenggat(formData.get("tenggat"));

  if (!judul || !tenggat) return;

  await prisma.tugas.create({
    data: { judul, mataKuliah, tenggat },
  });

  revalidatePath("/");
}

// 3. UPDATE: ubah data tugas berdasarkan ID (termasuk status selesai)
export async function updateTugas(formData: FormData) {
  const id = Number(formData.get("id"));
  const judul = String(formData.get("judul") ?? "").trim();
  const mataKuliah = String(formData.get("mataKuliah") ?? "").trim() || "Umum";
  const tenggat = parseTenggat(formData.get("tenggat"));
  // Checkbox yang tidak dicentang tidak ikut terkirim di FormData
  const selesai = formData.get("selesai") === "on";

  if (!id || !judul || !tenggat) return;

  await prisma.tugas.update({
    where: { id },
    data: { judul, mataKuliah, tenggat, selesai },
  });

  revalidatePath("/");
}

// 4. DELETE: hapus tugas berdasarkan ID
export async function deleteTugas(formData: FormData) {
  const id = Number(formData.get("id"));

  if (!id) return;

  await prisma.tugas.delete({
    where: { id },
  });

  revalidatePath("/");
}
