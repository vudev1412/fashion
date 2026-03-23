export type CategoryDto = {
  id: number;
  name: string;
};

export type CategoriesApiResponse = {
  data: CategoryDto[];
  error?: unknown | null;
  message?: string;
  statusCode: number;

  /**
   * Optional pagination fields.
   * Your sample response doesn't include cursor-related fields, so these are optional.
   * If backend later returns `nextCursor`, we can use it instead of deriving from last item id.
   */
  nextCursor?: number | null;
};

