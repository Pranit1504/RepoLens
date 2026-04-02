import io
import zipfile
import httpx
from pathlib import Path

SUPPORTED_EXTENSIONS = [
    ".py", ".java", ".js", ".ts", ".jsx", ".tsx",
    ".go", ".rb", ".php", ".cpp", ".c", ".h",
    ".cs", ".rs", ".kt", ".swift", ".md", ".yml",
    ".yaml", ".json", ".html", ".css", ".sql"
]

SKIP_DIRS = [
    "node_modules", "__pycache__", "target",
    "dist", "build", ".idea", ".vscode"
]

def extract_repo_name(repo_url: str) -> str:
    """Extracts repo name from GitHub URL."""
    return repo_url.rstrip("/").split("/")[-1].replace(".git", "")

async def fetch_repo_files(repo_url: str) -> tuple[str, list[dict]]:
    """
    Downloads repo as ZIP and extracts code files directly in memory.
    Returns (repo_name, list of {file_path, content})
    """
    repo_name = extract_repo_name(repo_url)

    # Build ZIP download URL
    # handles both formats:
    # https://github.com/user/repo
    # https://github.com/user/repo.git
    base_url = repo_url.rstrip("/").replace(".git", "")
    zip_url = f"{base_url}/archive/refs/heads/main.zip"

    print(f"Downloading {zip_url}...")

    async with httpx.AsyncClient(follow_redirects=True, timeout=60.0) as client:
        response = await client.get(zip_url)

        # Some repos use 'master' instead of 'main'
        if response.status_code == 404:
            zip_url = f"{base_url}/archive/refs/heads/master.zip"
            response = await client.get(zip_url)

        response.raise_for_status()

    print(f"Download complete. Processing ZIP in memory...")

    # Process ZIP entirely in memory — no disk writes
    zip_bytes = io.BytesIO(response.content)
    code_files = []

    with zipfile.ZipFile(zip_bytes) as zf:
        for zip_path in zf.namelist():
            path = Path(zip_path)

            # Skip directories
            if zip_path.endswith("/"):
                continue

            # Skip hidden folders
            if any(part.startswith(".") for part in path.parts):
                continue

            # Skip junk folders
            if any(skip in path.parts for skip in SKIP_DIRS):
                continue

            # Only process supported file types
            if path.suffix not in SUPPORTED_EXTENSIONS:
                continue

            try:
                content = zf.read(zip_path).decode("utf-8", errors="ignore")
                if content.strip():
                    # Remove the top-level zip folder prefix from path
                    # e.g. "repo-main/src/auth.py" -> "src/auth.py"
                    parts = path.parts[1:]
                    clean_path = str(Path(*parts)) if parts else zip_path
                    code_files.append({
                        "file_path": clean_path,
                        "content": content
                    })
            except Exception as e:
                print(f"Skipping {zip_path}: {e}")

    print(f"Found {len(code_files)} code files.")
    return repo_name, code_files