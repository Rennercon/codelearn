import Editor, { loader } from '@monaco-editor/react'
import * as monaco from 'monaco-editor/editor/editor.api'
import 'monaco-editor/languages/definitions/python/register'
import editorWorker from 'monaco-editor/editor/editor.worker?worker'

// подключаем monaco из node_modules, а не с CDN, чтобы редактор работал без интернета
self.MonacoEnvironment = {
  getWorker: () => new editorWorker(),
}
loader.config({ monaco })

interface Props {
  value: string
  onChange: (value: string) => void
  height?: string
}

export default function CodeEditor({ value, onChange, height = '420px' }: Props) {
  return (
    <div className="editor">
      <Editor
        height={height}
        language="python"
        value={value}
        onChange={(v) => onChange(v ?? '')}
        options={{
          minimap: { enabled: false },
          fontSize: 14,
          tabSize: 4,
          scrollBeyondLastLine: false,
          automaticLayout: true,
        }}
      />
    </div>
  )
}
