import os
from fastapi import FastAPI, UploadFile, File, Form
from pydantic import BaseModel
from typing import List, Optional
import google.generativeai as genai
import PIL.Image
import io
import json
from dotenv import load_dotenv

load_dotenv()

app = FastAPI()

# Configure Gemini
# Using gemini-1.5-flash for maximum compatibility across all API keys
api_key = os.getenv("GEMINI_API_KEY")
genai.configure(api_key=api_key)
model = genai.GenerativeModel('gemini-1.5-flash')

class OutfitRequest(BaseModel):
    items: str
    occasion: str
    weather: str
    comfort: str
    user_prompt: str
    user_profile: Optional[str] = None

@app.get("/")
async def root():
    return {"message": "Closet IQ Backend is running"}

@app.post("/categorize")
async def categorize_image(file: UploadFile = File(...)):
    try:
        image_data = await file.read()
        image = PIL.Image.open(io.BytesIO(image_data))
        
        prompt = """
        Analyze this clothing item for the 'Closet IQ' app.
        Return ONLY a JSON object with:
        - category: (Tops, Bottoms, Shoes, Accessories, or Outerwear)
        - subCategory: (Specific type, e.g., 'Oversized Hoodie', 'Cargo Pants')
        - color: (Primary color)
        - tags: (List 4 tags like 'minimalist', 'winter', 'breathable', 'formal')
        
        Ensure the response is ONLY valid JSON.
        """
        
        response = model.generate_content([prompt, image])
        # Clean response text and parse JSON
        clean_text = response.text.replace("```json", "").replace("```", "").strip()
        return json.loads(clean_text)
    except Exception as e:
        print(f"Error: {e}")
        return {"category": "Error", "color": "Error", "error": str(e)}

@app.post("/suggest_outfit")
async def suggest_outfit(request: OutfitRequest):
    try:
        prompt = f"""
        As an elite AI Fashion Stylist for 'Closet IQ', create 3 outfits based on:
        {request.user_profile or "User Profile not provided"}
        
        Requirements:
        - Occasion: {request.occasion}
        - Weather: {request.weather}
        - Comfort Level: {request.comfort}
        - Additional Request: {request.user_prompt}
        
        Inventory: {request.items}
        
        Return ONLY a JSON array. Each object MUST have:
        - "name": Catchy outfit name
        - "itemIds": Array of IDs used from the inventory
        - "note": Professional style advice
        
        Example: [{{"name": "Executive Minimalist", "itemIds": [1, 4], "note": "Professional yet comfortable for the office."}}]
        """
        
        response = model.generate_content(prompt)
        clean_text = response.text.replace("```json", "").replace("```", "").strip()
        return json.loads(clean_text)
    except Exception as e:
        print(f"Error: {e}")
        return []

if __name__ == "__main__":
    import uvicorn
    # Use 0.0.0.0 to allow connections from your Android phone/emulator
    uvicorn.run(app, host="0.0.0.0", port=8000)
