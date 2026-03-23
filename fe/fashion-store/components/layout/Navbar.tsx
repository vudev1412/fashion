"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect, useMemo, useState } from "react";

import { routes } from "@/constants/routes";
import { cn } from "@/utils/cn";
import { useCart } from "@/context/CartContext";

type NavbarLink = {
  label: string;
  href: string;
};

export type NavbarProps = {
  /** For now, pass this from context/server data when you have it. */
  cartCount?: number;
  links?: NavbarLink[];
};

const defaultLinks: NavbarLink[] = [
  { label: "Home", href: routes.home },
  { label: "Cart", href: routes.cart },
  { label: "Login", href: "/login" },
];

export function Navbar({ cartCount, links }: NavbarProps) {
  const pathname = usePathname();
  const navLinks = useMemo(() => links ?? defaultLinks, [links]);
  const { cartItems } = useCart();
  const derivedCartCount = useMemo(
    () => cartItems.reduce((sum, item) => sum + item.quantity, 0),
    [cartItems],
  );
  const effectiveCartCount = cartCount ?? derivedCartCount;
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    // Close menu when route changes (avoid synchronous setState-in-effect lint).
    setTimeout(() => setMobileOpen(false), 0);
  }, [pathname]);

  useEffect(() => {
    if (!mobileOpen) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape") setMobileOpen(false);
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [mobileOpen]);

  return (
    <header className="sticky top-0 z-50 border-b border-black/10 bg-white/80 backdrop-blur dark:border-white/10 dark:bg-black/50">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 sm:px-6">
        <Link
          href={routes.home}
          className="flex items-center gap-2 rounded-md outline-none focus-visible:ring-2 focus-visible:ring-zinc-400 dark:focus-visible:ring-zinc-600"
          aria-label="Fashion Store"
        >
          <span className="inline-flex h-9 w-9 items-center justify-center rounded-xl bg-zinc-900 text-sm font-semibold text-white dark:bg-white dark:text-black">
            FS
          </span>
          <span className="text-sm font-semibold tracking-tight text-zinc-950 dark:text-zinc-50">
            Fashion Store
          </span>
        </Link>

        <nav className="hidden items-center gap-1 sm:flex" aria-label="Primary">
          {navLinks.map((l) => {
            const active =
              l.href === "/"
                ? pathname === "/"
                : pathname?.startsWith(l.href);

            const isCart = l.href === routes.cart || l.label.toLowerCase() === "cart";

            return (
              <Link
                key={l.href}
                href={l.href}
                className={cn(
                  "rounded-full px-3 py-2 text-sm font-medium text-zinc-700 transition hover:bg-zinc-100 hover:text-zinc-950",
                  "outline-none focus-visible:ring-2 focus-visible:ring-zinc-400",
                  "dark:text-zinc-300 dark:hover:bg-white/10 dark:hover:text-zinc-50 dark:focus-visible:ring-zinc-600",
                  active && "bg-zinc-100 text-zinc-950 dark:bg-white/10 dark:text-zinc-50",
                )}
                aria-current={active ? "page" : undefined}
              >
                <span className="inline-flex items-center gap-2">
                  {isCart ? <CartIcon count={effectiveCartCount} /> : null}
                  <span>{l.label}</span>
                </span>
              </Link>
            );
          })}
        </nav>

        <div className="flex items-center gap-2 sm:hidden">
          <Link
            href={routes.cart}
            className="relative inline-flex h-10 w-10 items-center justify-center rounded-full border border-black/10 bg-white text-zinc-900 shadow-sm outline-none transition hover:bg-zinc-50 focus-visible:ring-2 focus-visible:ring-zinc-400 dark:border-white/10 dark:bg-black dark:text-zinc-50 dark:hover:bg-white/10 dark:focus-visible:ring-zinc-600"
            aria-label="Cart"
          >
            <CartIcon count={effectiveCartCount} iconOnly />
          </Link>

          <button
            type="button"
            className="inline-flex h-10 w-10 items-center justify-center rounded-full border border-black/10 bg-white text-zinc-900 shadow-sm outline-none transition hover:bg-zinc-50 focus-visible:ring-2 focus-visible:ring-zinc-400 dark:border-white/10 dark:bg-black dark:text-zinc-50 dark:hover:bg-white/10 dark:focus-visible:ring-zinc-600"
            onClick={() => setMobileOpen((v) => !v)}
            aria-label={mobileOpen ? "Close menu" : "Open menu"}
            aria-expanded={mobileOpen}
            aria-controls="mobile-nav"
          >
            {mobileOpen ? <XIcon /> : <MenuIcon />}
          </button>
        </div>
      </div>

      <div
        id="mobile-nav"
        className={cn(
          "sm:hidden",
          mobileOpen ? "block" : "hidden",
        )}
      >
        <div className="mx-auto max-w-6xl px-4 pb-4 sm:px-6">
          <div className="rounded-2xl border border-black/10 bg-white p-2 shadow-sm dark:border-white/10 dark:bg-black">
            {navLinks.map((l) => {
              const active =
                l.href === "/"
                  ? pathname === "/"
                  : pathname?.startsWith(l.href);
              const isCart = l.href === routes.cart || l.label.toLowerCase() === "cart";

              return (
                <Link
                  key={l.href}
                  href={l.href}
                  className={cn(
                    "flex items-center justify-between rounded-xl px-3 py-3 text-sm font-medium text-zinc-800 hover:bg-zinc-100",
                    "outline-none focus-visible:ring-2 focus-visible:ring-zinc-400",
                    "dark:text-zinc-200 dark:hover:bg-white/10 dark:focus-visible:ring-zinc-600",
                    active && "bg-zinc-100 dark:bg-white/10",
                  )}
                  aria-current={active ? "page" : undefined}
                >
                  <span>{l.label}</span>
                  {isCart ? <CartIcon count={effectiveCartCount} /> : null}
                </Link>
              );
            })}
          </div>
        </div>
      </div>
    </header>
  );
}

function CartIcon({ count, iconOnly }: { count: number; iconOnly?: boolean }) {
  const showBadge = count > 0;
  return (
    <span className={cn("relative inline-flex items-center", iconOnly && "justify-center")}>
      <svg
        viewBox="0 0 24 24"
        aria-hidden="true"
        className="h-5 w-5"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.8"
        strokeLinecap="round"
        strokeLinejoin="round"
      >
        <path d="M6 6h15l-1.5 9h-12z" />
        <path d="M6 6l-2 0" />
        <path d="M9 22a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
        <path d="M18 22a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
      </svg>
      {showBadge ? (
        <span className="absolute -right-2 -top-2 inline-flex min-w-5 items-center justify-center rounded-full bg-zinc-900 px-1.5 text-[11px] font-semibold leading-5 text-white dark:bg-white dark:text-black">
          {count > 99 ? "99+" : count}
        </span>
      ) : null}
    </span>
  );
}

function MenuIcon() {
  return (
    <svg
      viewBox="0 0 24 24"
      aria-hidden="true"
      className="h-5 w-5"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M4 7h16" />
      <path d="M4 12h16" />
      <path d="M4 17h16" />
    </svg>
  );
}

function XIcon() {
  return (
    <svg
      viewBox="0 0 24 24"
      aria-hidden="true"
      className="h-5 w-5"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M6 6l12 12" />
      <path d="M18 6l-12 12" />
    </svg>
  );
}

