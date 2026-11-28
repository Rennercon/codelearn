import ReactMarkdown from 'react-markdown'

export default function Markdown({ text }: { text: string | null }) {
  if (!text) return null
  return (
    <div className="markdown">
      <ReactMarkdown>{text}</ReactMarkdown>
    </div>
  )
}
