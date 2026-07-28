import type { CreateTaskInput, Task, UpdateTaskInput } from '../types/task'

const API_URL =
  import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1/tasks'

interface ApiError {
  message?: string
}

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
    },
  })

  if (!response.ok) {
    const body = (await response.json().catch(() => null)) as ApiError | null
    throw new Error(body?.message ?? `Request failed (${response.status})`)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export const taskApi = {
  list: () => request<Task[]>(API_URL),

  create: (task: CreateTaskInput) =>
    request<Task>(API_URL, {
      method: 'POST',
      body: JSON.stringify(task),
    }),

  update: (taskId: string, task: UpdateTaskInput) =>
    request<Task>(`${API_URL}/${taskId}`, {
      method: 'PUT',
      body: JSON.stringify(task),
    }),

  delete: (taskId: string) =>
    request<void>(`${API_URL}/${taskId}`, {
      method: 'DELETE',
    }),
}
