import { useEffect, useState } from 'react'

const API = "http://localhost:8080/api"

function App() {
  const [books, setBooks] = useState([])
  const [members, setMembers] = useState([])
  const [title, setTitle] = useState('')
  const [author, setAuthor] = useState('')
  const [isbn, setIsbn] = useState('')
  const [selectedMemberId, setSelectedMemberId] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    fetchBooks()
    fetchMembers()
  }, [])

  function fetchBooks() {
    fetch(`${API}/books`)
      .then((res) => res.json())
      .then(setBooks)
      .catch(() => setError('Failed to load books'))
  }

  function fetchMembers() {
    fetch(`${API}/members`)
      .then((res) => res.json())
      .then((data) => {
        setMembers(data)
        if (data.length > 0) {
          setSelectedMemberId(data[0].id)
        }
      })
      .catch(() => setError('Failed to load members'))
  }

  async function handleAddBook(e) {
    e.preventDefault()
    setError('')
    try {
      const res = await fetch(`${API}/books`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title, author, isbn }),
      })
      const data = await res.json()
      if (!res.ok) {
        setError(data.message || 'Failed to add book')
        return
      }
      setTitle('')
      setAuthor('')
      setIsbn('')
      fetchBooks()
    } catch {
      setError('Failed to add book')
    }
  }

  async function handleIssue(bookId) {
    setError('')
    if (!selectedMemberId) {
      setError('Select a member first')
      return
    }
    try {
      const res = await fetch(
        `${API}/issues/issue?bookId=${bookId}&memberId=${selectedMemberId}`,
        { method: 'POST' }
      )
      const data = await res.json()
      if (!res.ok) {
        setError(data.message || 'Failed to issue book')
        return
      }
      fetchBooks()
    } catch {
      setError('Failed to issue book')
    }
  }

  async function handleDelete(bookId) {
    setError('')
    try {
      const res = await fetch(`${API}/books/${bookId}`, { method: 'DELETE' })
      if (!res.ok) {
        const data = await res.json()
        setError(data.message || 'Failed to delete book')
        return
      }
      fetchBooks()
    } catch {
      setError('Failed to delete book')
    }
  }

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: '800px', margin: '0 auto', padding: '20px' }}>
      <h1>Library Management System</h1>

      {error && (
        <div style={{ background: '#fdd', color: '#900', padding: '10px', marginBottom: '15px', border: '1px solid #900' }}>
          {error}
        </div>
      )}

      <h2>Add a Book</h2>
      <form onSubmit={handleAddBook} style={{ marginBottom: '20px' }}>
        <input
          type="text"
          placeholder="Title"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          style={{ marginRight: '10px' }}
        />
        <input
          type="text"
          placeholder="Author"
          value={author}
          onChange={(e) => setAuthor(e.target.value)}
          style={{ marginRight: '10px' }}
        />
        <input
          type="text"
          placeholder="ISBN"
          value={isbn}
          onChange={(e) => setIsbn(e.target.value)}
          style={{ marginRight: '10px' }}
        />
        <button type="submit">Add Book</button>
      </form>

      <h2>Issue to Member</h2>
      <select
        value={selectedMemberId}
        onChange={(e) => setSelectedMemberId(e.target.value)}
        style={{ marginBottom: '20px' }}
      >
        {members.map((m) => (
          <option key={m.id} value={m.id}>
            {m.name}
          </option>
        ))}
      </select>

      <h2>Books</h2>
      <table border="1" cellPadding="8" style={{ borderCollapse: 'collapse', width: '100%' }}>
        <thead>
          <tr>
            <th>ID</th>
            <th>Title</th>
            <th>Author</th>
            <th>Available</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {books.map((b) => (
            <tr key={b.id}>
              <td>{b.id}</td>
              <td>{b.title}</td>
              <td>{b.author}</td>
              <td>{b.available ? 'Yes' : 'No'}</td>
              <td>
                <button onClick={() => handleIssue(b.id)} disabled={!b.available} style={{ marginRight: '10px' }}>
                  Issue
                </button>
                <button onClick={() => handleDelete(b.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default App
