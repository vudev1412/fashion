export type ApiError = {
  message: string;
  status?: number;
  code?: string;
  details?: unknown;
};

export type Page<T> = {
  items: T[];
  page: number;
  size: number;
  total: number;
};

