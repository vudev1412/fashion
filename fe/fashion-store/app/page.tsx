import Link from "next/link";

import { ProductCard } from "@/components/product/ProductCard";
import { routes } from "@/constants/routes";
import { mockProducts } from "@/constants/mockProducts";

export default function Home() {
  return (
    <div className="flex-1 bg-white font-sans text-zinc-950 dark:bg-black dark:text-zinc-50">
      <main className="mx-auto w-full max-w-6xl px-4 sm:px-6">
        <section className="relative mt-8 overflow-hidden rounded-3xl border border-black/10 bg-zinc-50 dark:border-white/10 dark:bg-white/5">
          <div className="grid gap-10 p-8 sm:p-12 lg:grid-cols-2 lg:items-center">
            <div>
              <p className="text-xs font-semibold tracking-[0.22em] text-zinc-600 dark:text-zinc-400">
                NEW SEASON EDIT
              </p>
              <h1 className="mt-4 text-balance text-4xl font-semibold leading-[1.05] tracking-tight sm:text-5xl">
                Modern essentials for a refined wardrobe.
              </h1>
              <p className="mt-5 max-w-xl text-pretty text-base leading-7 text-zinc-600 dark:text-zinc-400">
                Clean silhouettes, premium textures, and effortless layering. Discover pieces that
                feel elevated—every day.
              </p>
              <div className="mt-8 flex flex-col gap-3 sm:flex-row">
                <Link
                  href={routes.products}
                  className="inline-flex h-11 items-center justify-center rounded-full bg-zinc-950 px-6 text-sm font-semibold text-white transition hover:bg-zinc-800 dark:bg-white dark:text-black dark:hover:bg-zinc-200"
                >
                  Shop new arrivals
                </Link>
                <Link
                  href={routes.cart}
                  className="inline-flex h-11 items-center justify-center rounded-full border border-black/10 bg-white px-6 text-sm font-semibold text-zinc-950 transition hover:bg-zinc-50 dark:border-white/10 dark:bg-black dark:text-zinc-50 dark:hover:bg-white/10"
                >
                  View cart
                </Link>
              </div>
            </div>

            <div className="relative">
              <div className="aspect-[4/5] overflow-hidden rounded-2xl bg-gradient-to-br from-zinc-200 via-white to-zinc-200 dark:from-white/10 dark:via-white/5 dark:to-white/10">
                <div className="absolute inset-0 bg-[radial-gradient(circle_at_30%_20%,rgba(0,0,0,0.08),transparent_55%),radial-gradient(circle_at_70%_80%,rgba(0,0,0,0.06),transparent_55%)] dark:bg-[radial-gradient(circle_at_30%_20%,rgba(255,255,255,0.12),transparent_55%),radial-gradient(circle_at_70%_80%,rgba(255,255,255,0.10),transparent_55%)]" />
              </div>

              <div className="pointer-events-none absolute -bottom-5 -left-5 rounded-2xl border border-black/10 bg-white/80 px-4 py-3 text-sm shadow-sm backdrop-blur dark:border-white/10 dark:bg-black/60">
                Free delivery over <span className="font-semibold">$120</span>
              </div>
            </div>
          </div>
        </section>

        <section className="mt-12">
          <div className="flex items-end justify-between gap-4">
            <div>
              <h2 className="text-xl font-semibold tracking-tight">Featured</h2>
              <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-400">
                Curated pieces designed to mix, match, and elevate.
              </p>
            </div>
            <Link
              href={routes.products}
              className="text-sm font-semibold text-zinc-950 underline-offset-4 hover:underline dark:text-zinc-50"
            >
              Shop all
            </Link>
          </div>

          <div className="mt-6 grid grid-cols-2 gap-4 sm:grid-cols-3 sm:gap-6 lg:grid-cols-4">
            {mockProducts.slice(0, 8).map((p) => (
              <ProductCard key={p.id} product={p} href={`/product/${p.id}`} />
            ))}
          </div>
        </section>

        <section className="mt-14 mb-16 rounded-3xl border border-black/10 bg-zinc-50 p-8 dark:border-white/10 dark:bg-white/5 sm:p-10">
          <div className="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h3 className="text-lg font-semibold tracking-tight">Get 10% off your first order</h3>
              <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-400">
                Sign up for early access drops and exclusive edits.
              </p>
            </div>
            <div className="flex w-full flex-col gap-3 sm:w-auto sm:flex-row sm:items-center">
              <input
                type="email"
                placeholder="Email address"
                className="h-11 w-full rounded-full border border-black/10 bg-white px-4 text-sm outline-none placeholder:text-zinc-400 focus:ring-2 focus:ring-zinc-300 dark:border-white/10 dark:bg-black dark:placeholder:text-zinc-500 dark:focus:ring-zinc-700 sm:w-72"
              />
              <button
                type="button"
                className="h-11 rounded-full bg-zinc-950 px-6 text-sm font-semibold text-white transition hover:bg-zinc-800 dark:bg-white dark:text-black dark:hover:bg-zinc-200"
              >
                Subscribe
              </button>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}
