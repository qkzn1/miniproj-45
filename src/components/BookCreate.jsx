import { useState } from 'react'
import BookForm from './BookForm'
import { validateBook } from '../utils/validateBook'

function BookCreate({ onCreate, onCancel }) {

  // 입력 데이터 관리
  const [title, setTitle] = useState('')
  const [author, setAuthor] = useState('')
  const [type, setType] = useState('')
  const [content, setContent] = useState('')
  const [error, setError] = useState('')

  // 등록 버튼 클릭
  const handleSubmit = (e) => {
    e.preventDefault()

    // 비어 있거나 길이를 넘은 항목만 골라서 알림
    const errors = validateBook({ title, author, type, content })
    if (errors.length > 0) {
      setError(errors[0])
      alert(errors.join('\n'))
      return
    }

    setError('')

    const newBook = {
      title: title.trim(),
      author: author.trim(),
      type: type,
      content: content.trim(),
      coverImageUrl: ''
    }

    onCreate(newBook)
  }

  return (
    <div className="modal-overlay">
      <div className="book-modal">

        <h2>새 도서 등록</h2>
        <p>새로운 책을 내 서재에 추가해보세요.</p>

        <form onSubmit={handleSubmit}>

          <BookForm
            title={title}
            setTitle={setTitle}
            author={author}
            setAuthor={setAuthor}
            type={type}
            setType={setType}
            content={content}
            setContent={setContent}
          />

          {error && <p className="form-error" style={{ color: '#d9534f' }}>{error}</p>}

          <div className="form-buttons">
            <button type="submit" className="save-button">
              등록
            </button>

            <button
              type="button"
              className="cancel-button"
              onClick={onCancel}
            >
              취소
            </button>
          </div>

        </form>

      </div>
    </div>
  )
}

export default BookCreate