export type Money = {
  amount: number;
  currency: string; // e.g. "USD"
};

export type ProductImage = {
  url: string;
  alt?: string;
  /** Used by API-backed models to mark the preferred gallery thumbnail. */
  isThumbnail?: boolean;
};

export type ProductCategory = {
  name: string;
};

export type Product = {
  id: string;
  slug: string;
  name: string;
  description?: string;
  price: Money;
  images: ProductImage[];
  category?: ProductCategory;
  inStock: boolean;
  tags?: string[];
};

