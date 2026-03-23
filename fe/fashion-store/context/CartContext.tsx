"use client";

import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";

import type { Product } from "@/types/product";

type CartItem = {
  variantId: number;
  product: Product;
  quantity: number;
};

type CartContextValue = {
  cartItems: CartItem[];
  addToCart: (product: Product, variantId: number, quantity: number) => void;
  removeFromCart: (variantId: number) => void;
  getTotalPrice: () => number;
};

const CartContext = createContext<CartContextValue | undefined>(undefined);

const CART_STORAGE_KEY = "fashion_store_cart_v1";

function safeParseCartItems(raw: string | null): CartItem[] {
  if (!raw) return [];
  try {
    const parsed = JSON.parse(raw) as unknown;
    if (!Array.isArray(parsed)) return [];

    return parsed
      .map((item) => item as Partial<CartItem>)
      .filter(
        (item) =>
          typeof item?.variantId === "number" &&
          typeof item?.quantity === "number" &&
          item.quantity > 0 &&
          typeof (item.product as Product | undefined)?.id === "string",
      )
      .map((item) => ({
        variantId: item.variantId as number,
        quantity: item.quantity as number,
        product: item.product as Product,
      }));
  } catch {
    return [];
  }
}

export function CartProvider({ children }: { children: React.ReactNode }) {
  const [cartItems, setCartItems] = useState<CartItem[]>([]);

  useEffect(() => {
    // Hydrate cart from localStorage on first mount.
    const items = safeParseCartItems(window.localStorage.getItem(CART_STORAGE_KEY));
    // Avoid synchronous setState within effect (eslint rule).
    setTimeout(() => setCartItems(items), 0);
  }, []);

  useEffect(() => {
    // Persist cart any time it changes.
    window.localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(cartItems));
  }, [cartItems]);

  const addToCart = useCallback((product: Product, variantId: number, quantity: number) => {
    if (!Number.isFinite(variantId)) return;
    if (!Number.isFinite(quantity) || quantity <= 0) return;

    setCartItems((prev) => {
      const existingIndex = prev.findIndex((i) => i.variantId === variantId);
      if (existingIndex >= 0) {
        const next = [...prev];
        next[existingIndex] = {
          ...next[existingIndex],
          quantity: next[existingIndex].quantity + quantity,
          product, // keep latest snapshot
        };
        return next;
      }

      return [...prev, { variantId, product, quantity }];
    });
  }, []);

  const removeFromCart = useCallback((variantId: number) => {
    if (!Number.isFinite(variantId)) return;
    setCartItems((prev) => prev.filter((i) => i.variantId !== variantId));
  }, []);

  const getTotalPrice = useCallback(() => {
    // Assumes cart items share the same currency.
    return cartItems.reduce((sum, item) => sum + item.product.price.amount * item.quantity, 0);
  }, [cartItems]);

  const value = useMemo<CartContextValue>(
    () => ({
      cartItems,
      addToCart,
      removeFromCart,
      getTotalPrice,
    }),
    [cartItems, addToCart, removeFromCart, getTotalPrice],
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const ctx = useContext(CartContext);
  if (!ctx) {
    throw new Error("useCart must be used within a CartProvider");
  }
  return ctx;
}

