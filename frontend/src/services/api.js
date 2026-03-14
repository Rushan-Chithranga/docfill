import axios from 'axios';

const BASE = 'http://localhost:8081/api/documents';

export const api = {
  async process(excelFile, templateFile, outputType, onProgress) {
    const form = new FormData();
    form.append('excelFile', excelFile);
    if (templateFile) form.append('templateFile', templateFile);
    form.append('outputType', outputType);

    const { data } = await axios.post(`${BASE}/process`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: e => {
        if (onProgress && e.total) onProgress(Math.round((e.loaded / e.total) * 50));
      }
    });
    return data;
  },

  async preview(excelFile, templateFile, outputType) {
    const form = new FormData();
    form.append('excelFile', excelFile);
    if (templateFile) form.append('templateFile', templateFile);
    form.append('outputType', outputType);

    const { data } = await axios.post(`${BASE}/preview`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
      responseType: 'blob'
    });
    return data;
  },

  downloadUrl(token) {
    return `${BASE}/download/${token}`;
  },

  async schema() {
    const { data } = await axios.get(`${BASE}/schema`);
    return data;
  }
};
