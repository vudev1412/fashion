"use client";

import { useCallback, useEffect, useMemo, useState } from "react";

import { getCategories, ApiServiceError } from "@/services/api/categoriesService";
import type { CategoryDto } from "@/types/categoriesApi";

const PAGE_SIZE = 12;

function CategoryTile({
  category,
}: {
  category: CategoryDto;
}) {
  return (
    <div className="group rounded-2xl border border-black/10 bg-white p-4 transition hover:border-black/15 hover:bg-zinc-50 dark:border-white/10 dark:bg-black/20 dark:hover:border-white/15">
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <div className="text-sm font-semibold tracking-tight text-zinc-950 line-clamp-1 group-hover:text-zinc-900 dark:text-zinc-50 dark:group-hover:text-white">
            {category.name}
          </div>
          <div className="mt-2 text-xs font-medium text-zinc-500 dark:text-zinc-400">
            Category ID: {category.id}
          </div>
        </div>
      </div>
    </div>
  );
}

export default function CategoriesGrid() {
  const [categories, setCategories] = useState<CategoryDto[]>([]);
  const [cursor, setCursor] = useState<number | undefined>(undefined);
  const [hasMore, setHasMore] = useState(true);

  const [loading, setLoading] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(
    async ({ nextCursor }: { nextCursor?: number }) => {
      const res = await getCategories(nextCursor, PAGE_SIZE);
      return res.data;
    },
    [],
  );

  useEffect(() => {
    let cancelled = false;

    async function run() {
      setLoading(true);
      setError(null);
      try {
        const firstBatch = await load({ nextCursor: undefined });
        if (cancelled) return;

        setCategories(firstBatch);

        if (firstBatch.length < PAGE_SIZE) setHasMore(false);
        else setCursor(firstBatch[firstBatch.length - 1]?.id);
      } catch (e) {
        if (cancelled) return;
        if (e instanceof ApiServiceError) setError(e.message);
        else setError("Failed to load categories.");
      } finally {
        if (cancelled) return;
        setLoading(false);
      }
    }

    run();
    return () => {
      cancelled = true;
    };
  }, [load]);

  const onLoadMore = useCallback(async () => {
    if (!hasMore || loadingMore) return;

    setLoadingMore(true);
    setError(null);

    try {
      const nextBatch = await load({ nextCursor: cursor });
      setCategories((prev) => [...prev, ...nextBatch]);

      if (nextBatch.length < PAGE_SIZE) {
        setHasMore(false);
      } else {
        setCursor(nextBatch[nextBatch.length - 1]?.id);
      }
    } catch (e) {
      if (e instanceof ApiServiceError) setError(e.message);
      else setError("Failed to load more categories.");
    } finally {
      setLoadingMore(false);
    }
  }, [cursor, hasMore, load, loadingMore]);

  const grid = useMemo(() => {
    // Avoid flicker: always render stable grid wrapper.
    return categories;
  }, [categories]);

  return (
    <div className="flex-1 bg-white text-zinc-950 dark:bg-black dark:text-zinc-50">
      <main className="mx-auto w-full max-w-6xl px-4 py-10 sm:px-6">
        <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h1 className="text-2xl font-semibold tracking-tight sm:text-3xl">
              Categories
            </h1>
            <p className="mt-1 text-sm text-zinc-600 dark:text-zinc-400">
              Browse styles by category.
            </p>
          </div>
        </div>

        {error ? (
          <div className="mt-6 rounded-2xl border border-red-500/20 bg-red-50 p-4 text-sm text-red-900 dark:bg-red-500/10 dark:text-red-200">
            {error}
          </div>
        ) : null}

        <section className="mt-8">
          {loading ? (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 sm:gap-6 lg:grid-cols-4">
              {Array.from({ length: PAGE_SIZE }).map((_, idx) => (
                <div
                  key={idx}
                  className="animate-pulse rounded-2xl border border-black/10 bg-zinc-50 p-4 dark:border-white/10 dark:bg-white/5"
                >
                  <div className="h-4 w-3/4 rounded bg-zinc-200 dark:bg-white/10" />
                  <div className="mt-3 h-3 w-1/2 rounded bg-zinc-200 dark:bg-white/10" />
                </div>
              ))}
            </div>
          ) : (
            <>
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 sm:gap-6 lg:grid-cols-4">
                {grid.map((c) => (
                  <CategoryTile key={c.id} category={c} />
                ))}
              </div>

              <div className="mt-8 flex items-center justify-center">
                {hasMore ? (
                  <button
                    type="button"
                    onClick={onLoadMore}
                    disabled={loadingMore}
                    className="h-11 rounded-full bg-zinc-950 px-6 text-sm font-semibold text-white transition hover:bg-zinc-800 disabled:cursor-not-allowed disabled:opacity-60 dark:bg-white dark:text-black dark:hover:bg-zinc-200"
                  >
                    {loadingMore ? "Loading..." : "Load more"}
                  </button>
                ) : (
                  <div className="text-sm text-zinc-600 dark:text-zinc-400">
                    No more categories.
                  </div>
                )}
              </div>
            </>
          )}
        </section>
      </main>
    </div>
  );
}

