export const env = {
  /**
   * Public base URL for browser -> backend calls.
   * Example Spring Boot: http://localhost:8080/api
   */
  apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080/api",
} as const;

