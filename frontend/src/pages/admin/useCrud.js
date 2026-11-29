import { useState } from 'react'
import { useAction } from '../../hooks/useAction'

// Shared form logic of the admin pages: create, edit and delete one kind of item.
export function useCrud(resource, emptyForm, reload) {
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const action = useAction()

  function reset() {
    setEditingId(null)
    setForm(emptyForm)
    action.clearError()
  }

  function edit(id, values) {
    action.clearError()
    setEditingId(id)
    setForm(values)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function save(body) {
    const saved = await action.run(() => resource.save(editingId, body))
    if (saved) {
      reset()
      reload()
    }
  }

  async function remove(id, name) {
    if (!window.confirm(`Delete ${name}?`)) return
    const removed = await action.run(() => resource.remove(id))
    if (removed) {
      if (id === editingId) reset()
      reload()
    }
  }

  // Props that connect an input to one field of the form.
  function bind(name) {
    return {
      value: form[name],
      onChange: (event) => setForm((current) => ({ ...current, [name]: event.target.value })),
    }
  }

  return { editingId, form, setForm, bind, edit, reset, save, remove, action }
}
