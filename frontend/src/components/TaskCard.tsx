import type { Task } from '../types/task'

interface TaskCardProps {
  task: Task
  selected: boolean
  deleting: boolean
  onSelect: (task: Task) => void
  onDelete: (task: Task) => void
}

function formatDueDate(value: string) {
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    timeZone: 'UTC',
  }).format(new Date(`${value}T00:00:00Z`))
}

export function TaskCard({
  task,
  selected,
  deleting,
  onSelect,
  onDelete,
}: TaskCardProps) {
  return (
    <article
      className={`task-card${selected ? ' task-card--selected' : ''}`}
      onClick={() => onSelect(task)}
      aria-label={`Edit ${task.title}`}
    >
      <div className="task-card__top">
        <div className="task-card__title-group">
          <span className={`status-dot status-dot--${task.status.toLowerCase()}`} />
          <h3>{task.title}</h3>
        </div>
        <button
          className="icon-button"
          type="button"
          aria-label={`Delete ${task.title}`}
          title="Delete task"
          disabled={deleting}
          onClick={(event) => {
            event.stopPropagation()
            onDelete(task)
          }}
        >
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M4 7h16M9 7V4h6v3m3 0-1 13H7L6 7m4 4v5m4-5v5" />
          </svg>
        </button>
      </div>

      <p className="task-card__description">
        {task.description || 'No description provided.'}
      </p>

      <div className="task-card__meta">
        <div className="due-date">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M7 3v3m10-3v3M4 9h16M5 5h14a1 1 0 0 1 1 1v14H4V6a1 1 0 0 1 1-1Z" />
          </svg>
          {formatDueDate(task.dueDate)}
        </div>
        <div className="badges">
          <span className={`badge badge--${task.priority.toLowerCase()}`}>
            {task.priority.toLowerCase()}
          </span>
          <span className={`badge badge--${task.status.toLowerCase()}`}>
            {task.status === 'OPEN' ? 'Open' : 'Complete'}
          </span>
        </div>
      </div>
    </article>
  )
}
