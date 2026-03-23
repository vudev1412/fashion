"use client";

import { useEffect, useMemo, useState } from "react";

import { getProducts, ApiServiceError } from "@/services/api/productsService";
import type { ProductDto, ProductsApiResponse } from "@/types/productsApi";
import type { Product } from "@/types/product";
import { ProductCard } from "@/components/product/ProductCard";

const PAGE_SIZE = 20;
const UI_CURRENCY = "VND";

function dtoToUiProduct(dto: ProductDto): Product {
  return {
    id: String(dto.id),
    slug: String(dto.id),
    name: dto.name ?? `Product #${dto.id}`,
    description: dto.description,
    price: {
      amount: dto.price ?? 0,
      currency: UI_CURRENCY,
    },
    category: dto.category?.name ? { name: dto.category.name } : undefined,
    inStock: dto.status === "ACTIVE",
    images: dto.images.map((img) => ({
      url: img.imageUrl,
      alt: undefined,
      isThumbnail: img.isThumbnail,
    })),
    tags: undefined,
  };
}

function pageRange(current: number, total: number, maxButtons: number) {
  if (total <= maxButtons) return Array.from({ length: total }, (_, i) => i + 1);

  const half = Math.floor(maxButtons / 2);
  let start = Math.max(1, current - half);
  const end = Math.min(total, start + maxButtons - 1);

  // If we clipped the end, shift the start back.
  start = Math.max(1, end - maxButtons + 1);

  const result: number[] = [];
  for (let p = start; p <= end; p++) result.push(p);
  return result;
}

export default function ProductsListPage() {
  const [page, setPage] = useState(1); // UI is 1-based
  const [resp, setResp] = useState<ProductsApiResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function run() {
      setLoading(true);
      setError(null);

      try {
        const res = await getProducts(page - 1, PAGE_SIZE);
        if (cancelled) return;
        setResp(res);
      } catch (e) {
        if (cancelled) return;
        if (e instanceof ApiServiceError) setError(e.message);
        else setError("Failed to load products. Please try again.");
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    run();
    return () => {
      cancelled = true;
    };
  }, [page]);

  const products = useMemo(() => {
    const content = resp?.data.content ?? [];
    return content.map(dtoToUiProduct);
  }, [resp]);

  const totalPages = resp?.data.totalPages ?? 0;
  const showPagination = totalPages > 1;
  const canPrev = page > 1;
  const canNext = page < totalPages;

  const pages = useMemo(() => {
    if (!showPagination) return [];
    return pageRange(page, totalPages, 7);
  }, [page, showPagination, totalPages]);

  const addToCart = (product: Product) => {
    // Placeholder: wire to context/reducer later.
    console.log("Add to cart:", product.id);
  };

  return (
    <div className="flex-1 bg-white text-zinc-950 dark:bg-black dark:text-zinc-50">
      <main className="mx-auto w-full max-w-6xl px-4 py-10 sm:px-6">
        <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h1 className="text-2xl font-semibold tracking-tight sm:text-3xl">
              Products
            </h1>
            <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-400">
              Clean essentials, ready to ship.
            </p>
          </div>
        </div>

        {error ? (
          <div className="mt-8 rounded-2xl border border-red-500/20 bg-red-50 p-4 text-sm text-red-900 dark:bg-red-500/10 dark:text-red-200">
            {error}
          </div>
        ) : null}

        <section className="mt-8">
          {loading ? (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 sm:gap-6 lg:grid-cols-4 xl:grid-cols-5">
              {Array.from({ length: 10 }).map((_, idx) => (
                <div
                  key={idx}
                  className="animate-pulse rounded-2xl border border-black/10 bg-zinc-50 p-3 dark:border-white/10 dark:bg-white/5"
                >
                  <div className="aspect-[3/4] rounded-xl bg-zinc-200 dark:bg-white/10" />
                  <div className="mt-3 h-4 w-3/4 rounded bg-zinc-200 dark:bg-white/10" />
                  <div className="mt-2 h-3 w-1/2 rounded bg-zinc-200 dark:bg-white/10" />
                  <div className="mt-4 h-10 w-full rounded-full bg-zinc-200 dark:bg-white/10" />
                </div>
              ))}
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 sm:gap-6 lg:grid-cols-4">
              {products.map((p, idx) => {
                const dto = resp?.data.content[idx];
                return (
                  <ProductCard
                    key={p.id}
                    product={p}
                    onAddToCart={addToCart}
                    href={dto ? `/product/${dto.id}` : undefined}
                  />
                );
              })}
            </div>
          )}
        </section>

        {showPagination && !loading && !error ? (
          <div className="mt-10 flex flex-col items-center justify-center gap-4">
            <div className="text-sm text-zinc-600 dark:text-zinc-400">
              Page <span className="font-semibold text-zinc-950 dark:text-zinc-50">{page}</span> of{" "}
              <span className="font-semibold text-zinc-950 dark:text-zinc-50">{totalPages}</span>
            </div>

            <div className="flex flex-wrap items-center justify-center gap-2">
              <button
                type="button"
                disabled={!canPrev}
                onClick={() => canPrev && setPage((p) => p - 1)}
                className="h-10 rounded-full border border-black/10 bg-white px-4 text-sm font-semibold text-zinc-900 transition hover:bg-zinc-50 disabled:cursor-not-allowed disabled:opacity-60 dark:border-white/10 dark:bg-black/30 dark:text-zinc-50 dark:hover:bg-white/10"
              >
                Prev
              </button>

              {pages.map((p) => {
                const active = p === page;
                return (
                  <button
                    key={p}
                    type="button"
                    onClick={() => setPage(p)}
                    aria-current={active ? "page" : undefined}
                    className={
                      active
                        ? "h-10 rounded-full bg-zinc-950 px-4 text-sm font-semibold text-white dark:bg-white dark:text-black"
                        : "h-10 rounded-full border border-black/10 bg-white px-4 text-sm font-semibold text-zinc-900 transition hover:bg-zinc-50 dark:border-white/10 dark:bg-black/30 dark:text-zinc-50 dark:hover:bg-white/10"
                    }
                  >
                    {p}
                  </button>
                );
              })}

              <button
                type="button"
                disabled={!canNext}
                onClick={() => canNext && setPage((p) => p + 1)}
                className="h-10 rounded-full border border-black/10 bg-white px-4 text-sm font-semibold text-zinc-900 transition hover:bg-zinc-50 disabled:cursor-not-allowed disabled:opacity-60 dark:border-white/10 dark:bg-black/30 dark:text-zinc-50 dark:hover:bg-white/10"
              >
                Next
              </button>
            </div>
          </div>
        ) : null}
      </main>
    </div>
  );
}

