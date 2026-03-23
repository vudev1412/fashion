import type { Product } from "@/types/product";

export const mockProducts: Product[] = [
  {
    id: "p_001",
    slug: "tailored-wool-coat",
    name: "Tailored Wool Coat",
    category: { name: "Outerwear" },
    description: "Structured silhouette with premium wool blend.",
    price: { amount: 179, currency: "USD" },
    images: [
      {
        url: "https://picsum.photos/seed/coat/900/1200",
        alt: "Tailored wool coat on model",
        isThumbnail: true,
      },
    ],
    inStock: true,
    tags: ["New"],
  },
  {
    id: "p_002",
    slug: "minimal-knit-top",
    name: "Minimal Knit Top",
    category: { name: "Tops" },
    description: "Soft knit, clean lines, everyday essential.",
    price: { amount: 59, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/knit/900/1200", alt: "Minimal knit top", isThumbnail: true },
    ],
    inStock: true,
    tags: ["Bestseller"],
  },
  {
    id: "p_003",
    slug: "wide-leg-trousers",
    name: "Wide-Leg Trousers",
    category: { name: "Bottoms" },
    description: "High waist, fluid drape, tailored finish.",
    price: { amount: 89, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/trousers/900/1200", alt: "Wide-leg trousers", isThumbnail: true },
    ],
    inStock: true,
  },
  {
    id: "p_004",
    slug: "oversized-white-shirt",
    name: "Oversized White Shirt",
    category: { name: "Shirts" },
    description: "Crisp poplin. Oversized. Effortless.",
    price: { amount: 49, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/shirt/900/1200", alt: "Oversized white shirt", isThumbnail: true },
    ],
    inStock: true,
  },
  {
    id: "p_005",
    slug: "sleek-leather-bag",
    name: "Sleek Leather Bag",
    category: { name: "Accessories" },
    description: "Minimal hardware, premium feel.",
    price: { amount: 129, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/bag/900/1200", alt: "Sleek leather bag", isThumbnail: true },
    ],
    inStock: true,
  },
  {
    id: "p_006",
    slug: "classic-sneakers",
    name: "Classic Sneakers",
    category: { name: "Shoes" },
    description: "Clean profile. All-day comfort.",
    price: { amount: 79, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/sneakers/900/1200", alt: "Classic sneakers", isThumbnail: true },
    ],
    inStock: true,
  },
  {
    id: "p_007",
    slug: "ribbed-midi-dress",
    name: "Ribbed Midi Dress",
    category: { name: "Dresses" },
    description: "Ribbed knit with a flattering fit.",
    price: { amount: 99, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/dress/900/1200", alt: "Ribbed midi dress", isThumbnail: true },
    ],
    inStock: true,
    tags: ["Limited"],
  },
  {
    id: "p_008",
    slug: "denim-jacket",
    name: "Denim Jacket",
    category: { name: "Outerwear" },
    description: "Modern cut in washed denim.",
    price: { amount: 109, currency: "USD" },
    images: [
      { url: "https://picsum.photos/seed/denim/900/1200", alt: "Denim jacket", isThumbnail: true },
    ],
    inStock: false,
  },
];

