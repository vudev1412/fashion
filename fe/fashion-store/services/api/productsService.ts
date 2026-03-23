import axios, { AxiosError } from "axios";

import type {
  ProductDto,
  ProductsApiResponse,
} from "@/types/productsApi";

const API_BASE_URL = "http://localhost:8080/api/v1/products";

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15_000,
  headers: {
    "Content-Type": "application/json",
  },
});

export class ApiServiceError extends Error {
  status?: number;
  data?: unknown;

  constructor(message: string, options?: { status?: number; data?: unknown }) {
    super(message);
    this.name = "ApiServiceError";
    this.status = options?.status;
    this.data = options?.data;
  }
}

function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<unknown>;
    const status = axiosError.response?.status;
    const backend = axiosError.response?.data as
      | { message?: unknown; error?: unknown }
      | undefined;
    const backendMessage =
      (typeof backend?.message === "string" ? backend.message : undefined) ??
      (typeof backend?.error === "string" ? backend.error : undefined) ??
      axiosError.message;
    return status ? `${backendMessage} (HTTP ${status})` : String(backendMessage);
  }

  return error instanceof Error ? error.message : "Unknown API error";
}

export async function getProducts(
  page?: number,
  size?: number,
): Promise<ProductsApiResponse> {
  try {
    // API base URL already includes `/products`, so we call the base collection.
    const res = await api.get<ProductsApiResponse>("", {
      params: {
        ...(page !== undefined ? { page } : null),
        ...(size !== undefined ? { size } : null),
      },
    });

    return res.data;
  } catch (error) {
    throw new ApiServiceError(`Failed to fetch products: ${getErrorMessage(error)}`, {
      status: axios.isAxiosError(error) ? error.response?.status : undefined,
      data: axios.isAxiosError(error) ? error.response?.data : undefined,
    });
  }
}

export async function getProductById(id: number): Promise<ProductDto> {
  try {
    // API base URL already includes `/products`, so we call the detail resource.
    const res = await api.get<ProductDto>(`/${id}`);
    return res.data;
  } catch (error) {
    throw new ApiServiceError(
      `Failed to fetch product ${id}: ${getErrorMessage(error)}`,
      {
        status: axios.isAxiosError(error) ? error.response?.status : undefined,
        data: axios.isAxiosError(error) ? error.response?.data : undefined,
      },
    );
  }
}

