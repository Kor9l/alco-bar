export function ProfilePage() {
  const loginUrl = "http://localhost:8080/oauth2/authorization/google";
  return (
    <div>
      <h2>Profile</h2>
      <a href={loginUrl}>Sign in with Google</a>
    </div>
  );
}
