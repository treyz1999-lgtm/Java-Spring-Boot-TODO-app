export type TaskStatus = 'OPEN' | 'COMPLETE'
export type TaskPriority = 'HIGH' | 'MEDIUM' | 'LOW'

export interface Task {
  id: string
  title: string
  description: string | null
  dueDate: string
  status: TaskStatus
  priority: TaskPriority
  created: string
  updated: string
}

export interface CreateTaskInput {
  title: string
  description: string
  dueDate: string
  priority: TaskPriority
}

export interface UpdateTaskInput extends CreateTaskInput {
  status: TaskStatus
}
