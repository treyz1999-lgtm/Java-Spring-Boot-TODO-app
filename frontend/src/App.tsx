import { useCallback, useEffect, useMemo, useState } from 'react'
import { TaskForm } from './components/TaskForm'
import { TaskList } from './components/TaskList'
import { taskApi } from './services/taskApi'
import type { CreateTaskInput, Task, UpdateTaskInput } from './types/task'

function App() {
  const [tasks, setTasks] = useState<Task[]>([])
  const [selectedTask, setSelectedTask] = useState<Task | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [deletingId, setDeletingId] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  const loadTasks = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setTasks(await taskApi.list())
    } catch (requestError) {
      setError(
        requestError instanceof Error ? requestError.message : 'Unable to load tasks',
      )
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadTasks()
  }, [loadTasks])

  const counts = useMemo(
    () => ({
      total: tasks.length,
      open: tasks.filter((task) => task.status === 'OPEN').length,
      complete: tasks.filter((task) => task.status === 'COMPLETE').length,
    }),
    [tasks],
  )

  async function createTask(input: CreateTaskInput) {
    setSaving(true)
    setError(null)
    try {
      const created = await taskApi.create(input)
      setTasks((current) => [created, ...current])
    } catch (requestError) {
      setError(
        requestError instanceof Error ? requestError.message : 'Unable to create task',
      )
      throw requestError
    } finally {
      setSaving(false)
    }
  }

  async function updateTask(taskId: string, input: UpdateTaskInput) {
    setSaving(true)
    setError(null)
    try {
      const updated = await taskApi.update(taskId, input)
      setTasks((current) =>
        current.map((task) => (task.id === taskId ? updated : task)),
      )
      setSelectedTask(updated)
    } catch (requestError) {
      setError(
        requestError instanceof Error ? requestError.message : 'Unable to update task',
      )
      throw requestError
    } finally {
      setSaving(false)
    }
  }

  async function deleteTask(task: Task) {
    if (!window.confirm(`Delete “${task.title}”? This cannot be undone.`)) {
      return
    }

    setDeletingId(task.id)
    setError(null)
    try {
      await taskApi.delete(task.id)
      setTasks((current) => current.filter((item) => item.id !== task.id))
      if (selectedTask?.id === task.id) {
        setSelectedTask(null)
      }
    } catch (requestError) {
      setError(
        requestError instanceof Error ? requestError.message : 'Unable to delete task',
      )
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="brand">
          <div className="brand-mark">
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <path d="m7 12 3 3 7-7" />
            </svg>
          </div>
          <div>
            <h1>Todo List</h1>
            <p>Plan clearly. Finish confidently.</p>
          </div>
        </div>

        <div className="summary" aria-label="Task summary">
          <div>
            <strong>{counts.total}</strong>
            <span>Total</span>
          </div>
          <div>
            <strong>{counts.open}</strong>
            <span>Open</span>
          </div>
          <div>
            <strong>{counts.complete}</strong>
            <span>Complete</span>
          </div>
        </div>
      </header>

      {error && (
        <div className="error-banner" role="alert">
          <span>{error}</span>
          <button type="button" onClick={() => setError(null)} aria-label="Dismiss error">
            ×
          </button>
        </div>
      )}

      <main className="workspace">
        <section className="tasks-panel">
          <div className="section-heading">
            <div>
              <span className="eyebrow">Your workspace</span>
              <h2>Tasks</h2>
            </div>
            <button className="refresh-button" type="button" onClick={loadTasks}>
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path d="M20 11a8 8 0 1 0-2 5.3M20 5v6h-6" />
              </svg>
              Refresh
            </button>
          </div>
          <TaskList
            tasks={tasks}
            selectedTask={selectedTask}
            deletingId={deletingId}
            loading={loading}
            onSelect={setSelectedTask}
            onDelete={deleteTask}
          />
        </section>

        <TaskForm
          task={selectedTask}
          saving={saving}
          onCreate={createTask}
          onUpdate={updateTask}
          onCancelEdit={() => setSelectedTask(null)}
        />
      </main>
    </div>
  )
}

export default App
