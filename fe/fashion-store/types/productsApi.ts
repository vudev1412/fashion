/**
 * Types for Spring Boot /products response (Spring Data "Page" shape).
 *
 * Example response:
 * { data: { content: [...], pageable: {...}, sort: {...}, ... }, error: null, message: string, statusCode: number }
 */

export type ProductsApiResponse = {
  data: ProductsPage;
  error?: unknown | null;
  message?: string;
  statusCode: number;
};

export type ProductsPage = {
  content: ProductDto[];
  empty: boolean;
  first: boolean;
  last: boolean;
  number: number;
  numberOfElements: number;
  pageable: Pageable;
  size: number;
  sort: Sort;
  totalElements: number;
  totalPages: number;
};

export type Pageable = {
  offset: number;
  pageNumber: number;
  pageSize: number;
  paged: boolean;
  sort: Sort;
  unpaged: boolean;
};

export type Sort = {
  empty: boolean;
  sorted: boolean;
  unsorted: boolean;
};

export type ProductDto = {
  category: CategoryDto;
  description?: string;
  id: number;
  images: ProductImageDto[];
  name?: string;
  price?: number;
  status?: string;
  variants: ProductVariantDto[];
};

export type CategoryDto = {
  id: number;
  name?: string;
};

export type ProductImageDto = {
  id: number;
  imageUrl: string;
  isThumbnail: boolean;
};

export type ProductVariantDto = {
  color?: string;
  id: number;
  price?: number;
  quantity?: number;
  size?: string;
  sku?: string;
};

