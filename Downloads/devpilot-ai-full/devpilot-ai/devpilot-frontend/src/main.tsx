import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import './style.css'

type Source = { filePath: string; startLine: number; endLine: number; content: string }
type Answer = { answer: string; sources: Source[] }
type Affected = { type: string; filePath: string; depth: number; test: boolean }
type Repo = { id: string; fullName: string }
type Page<T> = { items: T[] }

async function api<T>(path: string, body?: unknown, method = body ? 'POST' : 'GET'): Promise<T> {
  const res = await fetch('/api/v1' + path, {
    method, headers: body ? { 'Content-Type': 'application/json' } : {}, body: body ? JSON.stringify(body) : undefined,
  })
  const json = await res.json().catch(() => null)
  if (!res.ok) throw new Error(json?.error?.message ?? `Request failed (${res.status})`)
  return json.data
}

async function workspaceId() {
  const page = await api<Page<{ id: string }>>('/workspaces')
  return page.items[0]?.id ?? (await api<{ id: string }>('/workspaces', { name: 'My workspace' })).id
}

function App() {
  const [repos, setRepos] = useState<Repo[]>([])
  const [repo, setRepo] = useState('')
  const [files, setFiles] = useState<string[]>([])
  const [file, setFile] = useState('')
  const [url, setUrl] = useState('')
  const [branch, setBranch] = useState('main')
  const [question, setQuestion] = useState('')
  const [type, setType] = useState('')
  const [answer, setAnswer] = useState<Answer>()
  const [affected, setAffected] = useState<Affected[]>()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function run(action: () => Promise<void>) {
    setBusy(true); setError('')
    try { await action() } catch (e) { setError((e as Error).message) } finally { setBusy(false) }
  }
  async function loadRepos() {
    const id = await workspaceId()
    setRepos((await api<Page<Repo>>(`/workspaces/${id}/repositories?size=100`)).items)
  }
  function select(id: string) {
    setRepo(id); setFiles([]); setFile(''); setAnswer(undefined); setAffected(undefined)
    if (id) run(async () => setFiles(await api<string[]>(`/repositories/${id}/files`)))
  }
  useEffect(() => { run(loadRepos) }, [])

  const add = () => run(async () => {
    const match = url.trim().match(/^https:\/\/github\.com\/([^/]+)\/([^/]+?)(\.git)?\/?$/)
    if (!match) throw new Error('Use https://github.com/owner/repo')
    const created = await api<Repo>(`/workspaces/${await workspaceId()}/repositories`, {
      name: match[2], fullName: `${match[1]}/${match[2]}`, provider: 'GITHUB', defaultBranch: branch,
      repositoryUrl: url.trim(), visibility: 'PUBLIC',
    })
    await loadRepos(); setRepo(created.id); setFiles([])
  })
  const index = () => run(async () => {
    await api(`/repositories/${repo}/index`, undefined, 'POST')
    setFiles(await api<string[]>(`/repositories/${repo}/files`))
  })
  const assist = (mode: 'REVIEW' | 'TESTS') =>
    run(async () => setAnswer(await api<Answer>(`/repositories/${repo}/assist`, { filePath: file, mode })))

  return (
    <main>
      <h1>DevPilot AI</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {busy && <p role="status">Working…</p>}
      <section>
        <h2>Repository</h2>
        <input aria-label="GitHub URL" placeholder="https://github.com/owner/repo" value={url} onChange={e => setUrl(e.target.value)} />
        <input aria-label="Branch" value={branch} onChange={e => setBranch(e.target.value)} />
        <button disabled={busy || !url} onClick={add}>Add</button><br />
        <select aria-label="Repository" value={repo} onChange={e => select(e.target.value)}>
          <option value="">{repos.length ? 'Select a repository' : 'No repositories yet'}</option>
          {repos.map(r => <option key={r.id} value={r.id}>{r.fullName}</option>)}
        </select>
        <button disabled={busy || !repo} onClick={index}>Index</button> {files.length} files indexed
      </section>
      {repo && <>
        <section>
          <h2>Ask</h2>
          <input aria-label="Question" placeholder="Where is login handled?" value={question} onChange={e => setQuestion(e.target.value)} />
          <button disabled={busy || !question} onClick={() => run(async () => setAnswer(await api<Answer>(`/repositories/${repo}/ask`, { question })))}>Ask</button><br />
          <select aria-label="File" value={file} onChange={e => setFile(e.target.value)}>
            <option value="">Select a file</option>
            {files.map(f => <option key={f}>{f}</option>)}
          </select>
          <button disabled={busy || !file} onClick={() => assist('REVIEW')}>Review</button>
          <button disabled={busy || !file} onClick={() => assist('TESTS')}>Draft tests</button>
          {answer && <>
            <pre>{answer.answer}</pre>
            {answer.sources.map(s => <details key={s.filePath + s.startLine}>
              <summary>{s.filePath}:{s.startLine}-{s.endLine}</summary><pre>{s.content}</pre>
            </details>)}
          </>}
        </section>
        <section>
          <h2>Change impact</h2>
          <input aria-label="Class name" placeholder="Class name" value={type} onChange={e => setType(e.target.value)} />
          <button disabled={busy || !type} onClick={() => run(async () => setAffected(await api<Affected[]>(`/repositories/${repo}/impact?type=${encodeURIComponent(type)}`)))}>Analyze</button>
          {affected && (affected.length === 0 ? <p>No dependents found.</p> :
            <ul>{affected.map(a => <li key={a.type}>{a.type} (depth {a.depth}{a.test ? ', test' : ''}) in {a.filePath}</li>)}</ul>)}
        </section>
      </>}
    </main>
  )
}

createRoot(document.getElementById('root')!).render(<App />)
