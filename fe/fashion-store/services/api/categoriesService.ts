import axios, { AxiosError } from "axios";

import type { CategoriesApiResponse } from "@/types/categoriesApi";

const API_BASE_URL = "http://localhost:8080/api/v1/categories";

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

    return status ? `${backendMessage} (HTTP ${status})` : backendMessage;
  }

  return error instanceof Error ? error.message : "Unknown API error";
}

export async function getCategories(
  cursor?: number,
  limit: number = 20,
): Promise<CategoriesApiResponse> {
  try {
    const res = await api.get<CategoriesApiResponse>("/", {
      params: {
        ...(cursor !== undefined ? { cursor } : null),
        limit,
      },
    });

    return res.data;
  } catch (error) {
    throw new ApiServiceError(`Failed to fetch categories: ${getErrorMessage(error)}`, {
      status: axios.isAxiosError(error) ? error.response?.status : undefined,
      data: axios.isAxiosError(error) ? error.response?.data : undefined,
    });
  }
}

