 "use client";

import Image from "next/image";
import React, { useEffect, useMemo, useState } from "react";

import { ApiServiceError, getProductById } from "@/services/api/productsService";
import type { ProductDto, ProductVariantDto } from "@/types/productsApi";

type PageProps = {
  params: Promise<{ id: string }>;
};

const UI_CURRENCY = "VND";

function formatVnd(amount?: number): string {
  const value = amount ?? 0;
  try {
    return new Intl.NumberFormat(undefined, {
      style: "currency",
      currency: UI_CURRENCY,
      maximumFractionDigits: 0,
    }).format(value);
  } catch {
    return `${UI_CURRENCY} ${value}`;
  }
}

function getImageUrl(product: ProductDto): string | null {
  const images = product.images ?? [];
  const thumb = images.find((img) => img.isThumbnail);
  return thumb?.imageUrl ?? images[0]?.imageUrl ?? null;
}

function getStockForVariant(variant: ProductVariantDto | undefined): number {
  return variant?.quantity ?? 0;
}

export default function ProductDetailPage({ params }: PageProps) {
  // Next.js App Router can pass `params` as a Promise for Client Components.
  // Unwrap it with React.use() to avoid the runtime error.
  const { id } = React.use(params);
  const idNum = Number(id);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [product, setProduct] = useState<ProductDto | null>(null);

  const variants = useMemo(() => product?.variants ?? [], [product]);

  const [selectedVariantId, setSelectedVariantId] = useState<number | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function run() {
      setLoading(true);
      setError(null);

      if (!Number.isFinite(idNum)) {
        setError("Invalid product id");
        setLoading(false);
        return;
      }

      try {
        const res = await getProductById(idNum);
        if (cancelled) return;
        setProduct(res);

        const firstAvailable = res.variants?.find((v) => (v.quantity ?? 0) > 0);
        setSelectedVariantId(firstAvailable?.id ?? res.variants?.[0]?.id ?? null);
      } catch (e) {
        if (cancelled) return;
        if (e instanceof ApiServiceError) {
          // If backend returns 404 for unknown ids, show the expected UX string.
          if (e.status === 404) setError("Invalid product id");
          else setError(e.message);
        } else {
          setError("Failed to load product. Please try again.");
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    run();
    return () => {
      cancelled = true;
    };
  }, [idNum]);

  const selectedVariant = useMemo(
    () => variants.find((v) => v.id === selectedVariantId),
    [variants, selectedVariantId],
  );

  const thumbUrl = product ? getImageUrl(product) : null;

  const canAddToCart = Boolean(
    product?.status === "ACTIVE" &&
      selectedVariantId !== null &&
      getStockForVariant(selectedVariant) > 0,
  );

  const onAddToCart = () => {
    if (!product || !selectedVariant) return;
    // Placeholder: wire to cart context later.
    console.log("Add to cart:", { productId: product.id, variantId: selectedVariant.id });
  };

  return (
    <div className="flex-1 bg-white text-zinc-950 dark:bg-black dark:text-zinc-50">
      <main className="mx-auto w-full max-w-6xl px-4 py-10 sm:px-6">
        {loading ? (
          <div className="grid gap-10 lg:grid-cols-2 lg:items-start">
            <div className="relative overflow-hidden rounded-3xl bg-zinc-100 dark:bg-white/5">
              <div className="aspect-[4/5] animate-pulse bg-zinc-200 dark:bg-white/10" />
            </div>
            <div className="space-y-4 lg:pt-2">
              <div className="h-6 w-2/3 animate-pulse rounded bg-zinc-200 dark:bg-white/10" />
              <div className="h-5 w-1/3 animate-pulse rounded bg-zinc-200 dark:bg-white/10" />
              <div className="h-4 w-full animate-pulse rounded bg-zinc-200 dark:bg-white/10" />
              <div className="h-4 w-5/6 animate-pulse rounded bg-zinc-200 dark:bg-white/10" />
              <div className="h-11 w-full animate-pulse rounded-full bg-zinc-200 dark:bg-white/10" />
              <div className="h-48 w-full animate-pulse rounded-2xl bg-zinc-100 dark:bg-white/5" />
            </div>
          </div>
        ) : error ? (
          <div className="mt-8 rounded-2xl border border-red-500/20 bg-red-50 p-4 text-sm text-red-900 dark:bg-red-500/10 dark:text-red-200">
            {error}
          </div>
        ) : !product ? (
          <div className="mt-8 text-sm text-zinc-600 dark:text-zinc-400">
            Product not found.
          </div>
        ) : (
          <div className="grid gap-10 lg:grid-cols-2 lg:items-start">
            <div className="relative overflow-hidden rounded-3xl bg-zinc-100 dark:bg-white/5">
              <div className="relative aspect-[4/5]">
                {thumbUrl ? (
                  <Image
                    src={thumbUrl}
                    alt={product.name ?? "Product image"}
                    fill
                    unoptimized
                    className="object-cover"
                    sizes="(max-width: 1024px) 100vw, 50vw"
                    priority
                  />
                ) : (
                  <div className="h-full w-full bg-zinc-100 dark:bg-white/5" />
                )}
              </div>
            </div>

            <div className="lg:pt-2">
              <h1 className="mt-2 text-3xl font-semibold tracking-tight sm:text-4xl">
                {product.name ?? `Product #${product.id}`}
              </h1>

              <div className="mt-3 text-lg font-semibold">
                {formatVnd(product.price)}
              </div>

              {product.description ? (
                <p className="mt-6 max-w-prose text-base leading-7 text-zinc-600 dark:text-zinc-400">
                  {product.description}
                </p>
              ) : null}

              <section className="mt-8">
                <h2 className="text-sm font-semibold text-zinc-950 dark:text-zinc-50">
                  Variants
                </h2>
                <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-400">
                  Choose size and color
                </p>

                <div className="mt-4 flex flex-wrap gap-2">
                  {variants.length ? (
                    variants.map((v) => {
                      const stock = v.quantity ?? 0;
                      const active = v.id === selectedVariantId;
                      const disabled = stock <= 0;
                      const label = `${v.color ?? "—"} • ${v.size ?? "—"}`;

                      return (
                        <button
                          key={v.id}
                          type="button"
                          disabled={disabled}
                          onClick={() => setSelectedVariantId(v.id)}
                          className={[
                            "h-10 rounded-full px-4 text-sm font-semibold transition",
                            active
                              ? "bg-zinc-950 text-white dark:bg-white dark:text-black"
                              : "border border-black/10 bg-white text-zinc-900 hover:bg-zinc-50 dark:border-white/10 dark:bg-black/20 dark:text-zinc-50 dark:hover:bg-white/10",
                            disabled
                              ? "cursor-not-allowed opacity-60 hover:bg-white dark:hover:bg-black/20"
                              : "",
                          ].join(" ")}
                          aria-pressed={active}
                          aria-label={`Variant: ${label}`}
                        >
                          <span className="truncate">{label}</span>
                        </button>
                      );
                    })
                  ) : (
                    <div className="text-sm text-zinc-600 dark:text-zinc-400">
                      No variants available.
                    </div>
                  )}
                </div>

                {selectedVariant ? (
                  <div className="mt-3 text-sm text-zinc-600 dark:text-zinc-400">
                    Selected:{" "}
                    <span className="font-semibold text-zinc-950 dark:text-zinc-50">
                      {selectedVariant.color ?? "—"} • {selectedVariant.size ?? "—"}
                    </span>
                  </div>
                ) : null}
              </section>

              <div className="mt-8 flex flex-col gap-3 sm:flex-row">
                <button
                  type="button"
                  disabled={!canAddToCart}
                  onClick={onAddToCart}
                  className="inline-flex h-11 items-center justify-center rounded-full bg-zinc-950 px-6 text-sm font-semibold text-white transition hover:bg-zinc-800 disabled:cursor-not-allowed disabled:opacity-60 disabled:hover:bg-zinc-950 dark:bg-white dark:text-black dark:hover:bg-zinc-200"
                >
                  Add to Cart
                </button>

                <button
                  type="button"
                  className="inline-flex h-11 items-center justify-center rounded-full border border-black/10 bg-white px-6 text-sm font-semibold text-zinc-950 transition hover:bg-zinc-50 dark:border-white/10 dark:bg-black/20 dark:text-zinc-50 dark:hover:bg-white/10"
                >
                  Add to Wishlist
                </button>
              </div>

              <div className="mt-8 rounded-2xl border border-black/10 bg-zinc-50 p-5 text-sm text-zinc-700 dark:border-white/10 dark:bg-white/5 dark:text-zinc-200">
                <div className="flex items-center justify-between">
                  <span className="font-medium">Availability</span>
                  <span className="font-semibold">
                    {product.status === "ACTIVE" ? "In stock" : "Out of stock"}
                  </span>
                </div>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
