import { useRef, useState } from "react";

const ACCEPTED_TYPES = [".mp3", ".wav", ".m4a", ".mp4"];

export default function UploadPanel({ onSubmit, disabled }) {
  const [selectedFile, setSelectedFile] = useState(null);
  const [dragActive, setDragActive] = useState(false);
  const inputRef = useRef(null);

  function handleFiles(fileList) {
    const file = fileList?.[0];
    if (file) setSelectedFile(file);
  }

  function handleDrop(e) {
    e.preventDefault();
    setDragActive(false);
    if (disabled) return;
    handleFiles(e.dataTransfer.files);
  }

  function handleSubmit() {
    if (!selectedFile) return;
    onSubmit(selectedFile);
  }

  return (
    <section className="panel">
      <h2 className="panel-title">Upload meeting audio</h2>

      <div
        className={`dropzone ${dragActive ? "dropzone-active" : ""}`}
        onDragOver={(e) => {
          e.preventDefault();
          if (!disabled) setDragActive(true);
        }}
        onDragLeave={() => setDragActive(false)}
        onDrop={handleDrop}
        onClick={() => !disabled && inputRef.current?.click()}
        role="button"
        tabIndex={0}
        aria-label="Choose an audio file to upload"
      >
        <input
          ref={inputRef}
          type="file"
          accept={ACCEPTED_TYPES.join(",")}
          hidden
          disabled={disabled}
          onChange={(e) => handleFiles(e.target.files)}
        />
        <span className="dropzone-hint">
          {selectedFile ? "Choose a different file" : "Choose file or drag it here"}
        </span>
        <span className="dropzone-formats">MP3, WAV, M4A, MP4</span>
      </div>

      {selectedFile && (
        <p className="selected-file">
          Selected file: <span className="mono">{selectedFile.name}</span>
        </p>
      )}

      <button
        className="btn-primary"
        onClick={handleSubmit}
        disabled={disabled || !selectedFile}
      >
        Generate summary
      </button>
    </section>
  );
}
