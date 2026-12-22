"use client";

import HeadphonesOutlinedIcon from '@mui/icons-material/HeadphonesOutlined';
import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Modal } from "@/components/ui/Modal";
import { SelectField } from "@/components/ui/SelectField";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { TextField } from "@/components/ui/TextField";

const rows = [
  { title: "ქალაქი, რომელიც არ იძინებს", author: "ნინო ბერიძე", length: "14:20" },
  { title: "ბიბლიოთეკა ღამით", author: "გიორგი კაპანაძე", length: "6:40" },
];

export function Showcase() {
  const [open, setOpen] = useState(false);

  return (
    <main className="mx-auto flex max-w-page flex-col gap-12 px-4 py-12 lg:px-20">
      <h1 className="font-heading text-section text-navy">საერთო კომპონენტები</h1>

      <section className="flex flex-wrap items-end gap-6">
        <Button>მეტის ჩვენება</Button>
        <Button disabled>გათიშული</Button>
        <Button onClick={() => setOpen(true)}>ფანჯრის გახსნა</Button>
      </section>

      <section className="grid gap-6 md:grid-cols-3">
        <TextField label="ავტორის ძებნა" placeholder="სახელი და გვარი" />
        <TextField label="სათაური" error="ველი სავალდებულოა" />
        <SelectField label="სემესტრი" options={[{ value: "fall", label: "შემოდგომა" }, { value: "spring", label: "გაზაფხული" }]} />
      </section>

      <section className="grid gap-12 md:grid-cols-3">
        <Card
          href="#"
          eyebrow="SEU On Air · მოუსმინე"
          title="ბიბლიოთეკა ღამით"
          meta="გიორგი კაპანაძე · 18.11.2026"
          badge={{ icon: <HeadphonesOutlinedIcon fontSize="inherit" />, text: "6:40" }}
        />
      </section>

      <Table
        rows={rows}
        rowKey={(row) => row.title}
        columns={[
          { key: "title", header: "სათაური", cell: (row) => <strong>{row.title}</strong> },
          { key: "author", header: "ავტორი", cell: (row) => row.author },
          { key: "length", header: "ხანგრძლივობა", cell: (row) => row.length },
        ]}
      />

      <section className="grid gap-6 md:grid-cols-3">
        <StateMessage state="loading" text="იტვირთება…" />
        <StateMessage state="empty" text="მასალა ვერ მოიძებნა" />
        <StateMessage state="error" text="სერვერთან დაკავშირება ვერ მოხერხდა" />
      </section>

      <Modal open={open} title="წაშლის დადასტურება" closeLabel="დახურვა" onClose={() => setOpen(false)}>
        <p className="mb-6 text-body">ნამდვილად გსურთ მასალის წაშლა?</p>
        <Button onClick={() => setOpen(false)}>გაუქმება</Button>
      </Modal>
    </main>
  );
}
