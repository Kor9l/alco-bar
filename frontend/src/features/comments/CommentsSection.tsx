import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { FormEvent, useEffect, useState } from "react";
import { api, shareLink } from "../shared/api";

type ProductComment = { id: number; text: string; parentComment?: { id: number } };

type Props = {
  productId?: number;
  brandId?: number;
};

export function CommentsSection({ productId, brandId }: Props) {
  const [comments, setComments] = useState<ProductComment[]>([]);
  const [text, setText] = useState("");
  const [replyTo, setReplyTo] = useState<number | null>(null);

  const isProduct = Boolean(productId);

  useEffect(() => {
    const load = async () => {
      const path = isProduct ? `/products/${productId}/comments` : `/brands/${brandId}/comments`;
      setComments(await api<ProductComment[]>(path));
    };
    load();

    const client = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
      reconnectDelay: 1000
    });
    client.onConnect = () => {
      const topic = isProduct ? `/topic/products/${productId}/comments` : `/topic/brands/${brandId}/comments`;
      client.subscribe(topic, (message) => {
        const payload = JSON.parse(message.body) as ProductComment;
        setComments((prev) => [...prev, payload]);
      });
    };
    client.activate();
    return () => client.deactivate();
  }, [brandId, isProduct, productId]);

  async function submit(e: FormEvent) {
    e.preventDefault();
    const path = isProduct ? `/products/${productId}/comments` : `/brands/${brandId}/comments`;
    const body = isProduct ? { text, parentCommentId: replyTo } : { text };
    await api(path, { method: "POST", body: JSON.stringify(body) });
    setText("");
    setReplyTo(null);
  }

  return (
    <section>
      <h4>Comments</h4>
      <form onSubmit={submit}>
        <input value={text} onChange={(e) => setText(e.target.value)} placeholder="Write comment" required />
        <button type="submit">Send</button>
      </form>
      <ul>
        {comments.map((comment) => (
          <li key={comment.id}>
            {comment.text}
            {isProduct && <button onClick={() => setReplyTo(comment.id)}>Reply</button>}
            <button onClick={() => shareLink(`/comments/${comment.id}`)}>Share comment</button>
          </li>
        ))}
      </ul>
    </section>
  );
}
