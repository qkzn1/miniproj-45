// 도서 입력값 검사 (서버 Book.java 검증 메시지와 동일한 문구 사용)
export const validateBook = ({ title = '', author = '', type = '', content = '' }) => {
  const messages = []

  if (title.trim() === '') messages.push('제목을 입력해주세요.')
  else if (title.trim().length > 50) messages.push('제목은 50자 이하여야 합니다.')

  if (author.trim() === '') messages.push('작가를 입력해주세요.')
  else if (author.trim().length > 30) messages.push('작가명은 30자 이하여야 합니다.')

  if (type.trim() === '') messages.push('장르를 선택해주세요.')

  if (content.trim() === '') messages.push('도서 내용을 입력해주세요.')

  return messages
}
