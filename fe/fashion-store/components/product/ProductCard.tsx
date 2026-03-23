"use client";

import Image from "next/image";
import Link from "next/link";

import type { Product } from "@/types/product";
import { formatMoney } from "@/utils/formatMoney";
import { cn } from "@/utils/cn";

export type ProductCardProps = {
  product: Product;
  onAddToCart?: (product: Product) => void;
  /** Optional: override product page link (defaults to `/products/${slug}`) */
  href?: string;
};

export function ProductCard({ product, onAddToCart, href }: ProductCardProps) {
  const image =
    product.images.find((img) => img.isThumbnail) ?? product.images[0];
  const productHref = href ?? `/products/${product.slug}`;

  return (
    <div
      className={cn(
        "group h-full overflow-hidden rounded-2xl border border-black/10 bg-white",
        "transition hover:border-black/15 hover:shadow-sm",
        "dark:border-white/10 dark:bg-black/20 dark:hover:border-white/15",
      )}
    >
      <div className="relative aspect-[3/4] overflow-hidden bg-zinc-50 dark:bg-white/5">
        <Link
          href={productHref}
          className={cn(
            "absolute inset-0 block",
            "outline-none focus-visible:ring-2 focus-visible:ring-zinc-400 dark:focus-visible:ring-zinc-600",
          )}
          aria-label={product.name}
        >
          {image?.url ? (
            <Image
              src={image.url}
              alt={image.alt ?? product.name}
              fill
              unoptimized
              className="object-cover transition duration-500 group-hover:scale-[1.04]"
              sizes="(max-width: 640px) 50vw, (max-width: 1024px) 33vw, 25vw"
            />
          ) : null}
        </Link>

        <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-black/10 via-transparent to-transparent opacity-0 transition group-hover:opacity-100" />

        {product.inStock ? null : (
          <div className="absolute bottom-3 left-3 rounded-full bg-zinc-900/90 px-2.5 py-1 text-xs font-semibold text-white backdrop-blur dark:bg-white/90 dark:text-black">
            Out of stock
          </div>
        )}
      </div>

      <div className="flex flex-col gap-2 px-4 pb-4 pt-3">
        <div className="flex items-start justify-between gap-3">
          <div className="min-w-0">
            {product.category?.name ? (
              <div className="text-xs font-semibold tracking-wide text-zinc-500 dark:text-zinc-300">
                {product.category.name}
              </div>
            ) : null}

            <Link
              href={productHref}
              className={cn(
                "mt-1 block truncate text-sm font-semibold tracking-tight text-zinc-950",
                "outline-none focus-visible:ring-2 focus-visible:ring-zinc-400 dark:focus-visible:ring-zinc-600",
                "dark:text-zinc-50",
              )}
            >
              {product.name}
            </Link>
          </div>

          <div className="shrink-0 text-sm font-semibold text-zinc-950 dark:text-zinc-50">
            {formatMoney(product.price)}
          </div>
        </div>

        <button
          type="button"
          disabled={!product.inStock}
          onClick={() => onAddToCart?.(product)}
          className={cn(
            "mt-1 inline-flex h-10 w-full items-center justify-center rounded-full px-4 text-sm font-semibold transition",
            "border border-black/10 bg-white text-zinc-950 hover:bg-zinc-50",
            "dark:border-white/10 dark:bg-black/30 dark:text-zinc-50 dark:hover:bg-white/10",
            "disabled:cursor-not-allowed disabled:opacity-60 disabled:hover:bg-white dark:disabled:hover:bg-black",
          )}
        >
          Add to cart
        </button>
      </div>
    </div>
  );
}

