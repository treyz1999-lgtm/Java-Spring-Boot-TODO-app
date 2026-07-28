import type { Task } from '../types/task'
import { TaskCard } from './TaskCard'

interface TaskListProps {
  tasks: Task[]
  selectedTask: Task | null
  deletingId: string | null
  loading: boolean
  onSelect: (task: Task) => void
  onDelete: (task: Task) => void
}

export function TaskList({
  tasks,
  selectedTask,
  deletingId,
  loading,
  onSelect,
  onDelete,
}: TaskListProps) {
  if (loading) {
    return (
      <div className="state-panel" role="status">
        <span className="spinner" />
        <h3>Loading your tasks</h3>
        <p>Getting everything organized…</p>
      </div>
    )
  }

  if (tasks.length === 0) {
    return (
      <div className="state-panel">
        <div className="empty-icon">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M9 11l2 2 4-4m5 3a8 8 0 1 1-16 0 8 8 0 0 1 16 0Z" />
          </svg>
        </div>
        <h3>Your list is clear</h3>
        <p>Create your first task and start making progress.</p>
      </div>
    )
  }

  return (
    <div className="task-list">
      {tasks.map((task) => (
        <TaskCard
          key={task.id}
          task={task}
          selected={selectedTask?.id === task.id}
          deleting={deletingId === task.id}
          onSelect={onSelect}
          onDelete={onDelete}
        />
      ))}
    </div>
  )
}
