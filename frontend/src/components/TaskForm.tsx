import { useEffect, useState, type FormEvent } from 'react'
import type {
  CreateTaskInput,
  Task,
  TaskPriority,
  TaskStatus,
  UpdateTaskInput,
} from '../types/task'

interface TaskFormProps {
  task: Task | null
  saving: boolean
  onCreate: (input: CreateTaskInput) => Promise<void>
  onUpdate: (taskId: string, input: UpdateTaskInput) => Promise<void>
  onCancelEdit: () => void
}

const initialForm = {
  title: '',
  description: '',
  dueDate: '',
  priority: 'MEDIUM' as TaskPriority,
  status: 'OPEN' as TaskStatus,
}

export function TaskForm({
  task,
  saving,
  onCreate,
  onUpdate,
  onCancelEdit,
}: TaskFormProps) {
  const [form, setForm] = useState(initialForm)

  useEffect(() => {
    setForm(
      task
        ? {
            title: task.title,
            description: task.description ?? '',
            dueDate: task.dueDate,
            priority: task.priority,
            status: task.status,
          }
        : initialForm,
    )
  }, [task])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const baseInput = {
      title: form.title.trim(),
      description: form.description.trim(),
      dueDate: form.dueDate,
      priority: form.priority,
    }

    if (task) {
      await onUpdate(task.id, { ...baseInput, status: form.status })
    } else {
      await onCreate(baseInput)
      setForm(initialForm)
    }
  }

  return (
    <section className="form-panel">
      <div className="section-heading">
        <div>
          <span className="eyebrow">{task ? 'Selected task' : 'Quick add'}</span>
          <h2>{task ? 'Edit task' : 'Create a task'}</h2>
        </div>
        {task && (
          <button className="text-button" type="button" onClick={onCancelEdit}>
            Cancel
          </button>
        )}
      </div>

      <form onSubmit={handleSubmit}>
        <label>
          Title
          <input
            type="text"
            value={form.title}
            onChange={(event) => setForm({ ...form, title: event.target.value })}
            placeholder="What needs to get done?"
            maxLength={140}
            required
          />
        </label>

        <label>
          Description
          <textarea
            value={form.description}
            onChange={(event) =>
              setForm({ ...form, description: event.target.value })
            }
            placeholder="Add details or helpful context..."
            rows={5}
          />
        </label>

        <div className="form-row">
          <label>
            Due date
            <input
              type="date"
              value={form.dueDate}
              onChange={(event) => setForm({ ...form, dueDate: event.target.value })}
              required
            />
          </label>
          <label>
            Priority
            <select
              value={form.priority}
              onChange={(event) =>
                setForm({
                  ...form,
                  priority: event.target.value as TaskPriority,
                })
              }
            >
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </label>
        </div>

        {task && (
          <label>
            Status
            <select
              value={form.status}
              onChange={(event) =>
                setForm({ ...form, status: event.target.value as TaskStatus })
              }
            >
              <option value="OPEN">Open</option>
              <option value="COMPLETE">Complete</option>
            </select>
          </label>
        )}

        <button className="primary-button" type="submit" disabled={saving}>
          <svg viewBox="0 0 24 24" aria-hidden="true">
            {task ? (
              <path d="M4 20h4l11-11-4-4L4 16v4Zm9-13 4 4" />
            ) : (
              <path d="M12 5v14M5 12h14" />
            )}
          </svg>
          {saving ? 'Saving…' : task ? 'Save changes' : 'Create task'}
        </button>
      </form>
    </section>
  )
}
