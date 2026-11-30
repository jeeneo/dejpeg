> [!CAUTION]
> Running for an extended amount of time can make your device run hot, please monitor device temperature

Models have an info icon you can tap to show this info as well

## Recommended

### Compression:

**FBCNN** ([source](https://github.com/jiaxi-jiang/FBCNN)):

- [Color](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/compression/FBCNN/fbcnn_color_int8hybrid_t256.tflite?download=true)
- [Grayscale](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/compression/FBCNN/fbcnn_gray_int8hybrid_t256.tflite?download=true)
- [Double grayscale](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/compression/FBCNN/fbcnn_gray_double_int8hybrid_t256.tflite?download=true)

Note: int8 FBCNN models have weird color artifacts if ran on CPU, a fix will be implemented soon.

**Jaywreck3** ([source](https://openmodeldb.info/models/NMKD-Jaywreck3-Lite))
- [NMKD-Jaywreck3-Lite](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/compression/Jaywreck3/1x-NMKD-Jaywreck3-Lite-int8hybrid_nhwc_t256.tflite?download=true)

### Noise/Blur:

**SCUNet** ([source](https://github.com/cszn/SCUNet)):

SCUNet behaves differently with many types of noise, there is no universal type. For numbered variants, higher is stronger.

- [Color (GAN)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/color/scunet_color_real_gan_fp16_t256.tflite?download=true)
  - Can add realistic textures or details which can look more natural
- [Color (PSNR)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/color/scunet_color_real_psnr_fp16_t256.tflite?download=true)
  - Matches pixel-level similarity. Can be less detailed
- [Color (15)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/color/scunet_color_15_fp16_t256.tflite?download=true)
- [Color (25)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/color/scunet_color_25_fp16_t256.tflite?download=true)
- [Color (50)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/color/scunet_color_50_fp16_t256.tflite?download=true)
- [Grayscale (15)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/gray/scunet_gray_15_fp16_t256.tflite?download=true)
- [Grayscale (25)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/gray/scunet_gray_25_fp16_t256.tflite?download=true)
- [Grayscale (50)](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/SCUNet/gray/scunet_gray_50_fp16_t256.tflite?download=true)

**Archivist** ([source](https://github.com/Loganavter/Archivist-Project-Denoiser)):

- [Archivist AntiLines](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/archivist/1x-Archivist_AntiLines_fp16_t512.tflite?download=true)
  - Designed to remove linear artifacts, especially horizontal lines
- [Archivist Medium](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/archivist/1x-Archivist_Medium_fp16_t512.tflite?download=true)
  - Removing common film grain and dirt
- [Archivist RGB](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/archivist/1x-Archivist_RGB_fp16_t512.tflite?download=true)
  - Heavy chromatic (color) noise and severe color channel degradation
- [Archivist Rough](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/archivist/1x-Archivist_Rough_fp16_t512.tflite?download=true)
  - Degraded footage, attempts to reconstruct heavily damaged or lost details
- [Archivist Soft](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/archivist/1x-Archivist_Soft_fp16_t512.tflite?download=true)
  - Gentle denoising while preserving original film grain

**NAFNet** ([source](https://github.com/megvii-research/nafnet))

- [NAFNet-GoPro](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/NAFNet/NAFNet-GoPro.tflite?download=true) ([source](https://huggingface.co/litert-community/NAFNet-GoPro-width32-LiteRT))
  - Motion blur (note: this model can behave weirdly)
- [NAFNet-SIDD](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/NAFNet/NAFNet-SIDD.tflite?download=true) ([source](https://huggingface.co/litert-community/NAFNet-SIDD-width32-LiteRT))
  - General noise, similar to SCUNet

**DRUNet** ([source](https://github.com/cszn/DPIR))

DRUNet can be good for noise and compression

- [DRUNet Color](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/DRUNet/drunet_color_fp16_t384.tflite?download=true)
- [DRUNet Gray](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/noise/DRUNet/drunet_gray_fp16_t384.tflite?download=true)

## Others

These models have more targeted usages

### Background removal

**BriaAI RMBG**

- [RMBG 1.4](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/background-removal/RMBG/BriaAI_RMBG_1.4_int8hybrid_t1024.tflite?download=true) ([source](https://huggingface.co/briaai/RMBG-1.4))

**u2net** ([source](https://github.com/xuebinqin/u-2-net))

- [u2net](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/background-removal/u2net/u2net_fp16_t320.tflite?download=true)

**DIS IS-Net**

- [IS-Net](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/background-removal/IS-Net/IS-Net_fp16_t1024.tflite?download=true) ([source](https://github.com/xuebinqin/DIS))

### Colorization

**DDColor**

Adds color to greyscale images

- [DDColor-tiny](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/colorization/ddcolor_tiny_fp16.tflite?download=true) ([source](https://huggingface.co/AtlasPilotPuppy1/ddcolor-tiny-litert))

### Small models

*Miscellaneous usages*

[AnimeUndeint Compact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-AnimeUndeint-Compact_fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/AnimeUndeint-Compact))
  - Compression, jagged lines

[Book Compact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1xBook-Compact-fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/Book-Compact))
  - For normalizing texts or scans of books, output is black and white

[BroadcastToStudio Compact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-BroadcastToStudio_Compact-fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/BroadcastToStudio-Compact))
 - Restoration of cartoons or over the air compression

[Dotzilla Compact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-Dotzilla-Compact_fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-Dotzilla-Compact))
 - [Dot crawl](https://en.wikipedia.org/wiki/Dot_crawl) removal

[HurrDeblur SuperUltraCompact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-HurrDeblur-SuperUltraCompact_fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-HurrDeblur-SuperUltraCompact))
 - Sharpening and deblurring for animation

[OverExposureCorrection compact](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1xOverExposureCorrection_compact-fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-ExposureCorrection-compact))
 - Exposure correction of photos

[RGB max Denoise](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-RGB-max-Denoise-fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-RGB-max-Denoise))
 - Harsh animation noise and compression removal. Turns photos into cartoon-like imagery.

[span anime pretrain](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-span-anime-pretrain-fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-span-anime-pretrain))
 - Good for animation, comics, anime, and some photos

[StarSample V2.0 Lite NS](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x_StarSample_V2.0_Lite_NS_fp16_t512.tflite?download=true) ([source](https://github.com/Derpiesaurus/models))
 - A kind of cartoon cleanup, see https://github.com/Derpiesaurus/models (can also cartoonize)

[SuperUltraCompact Pretrain](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-SuperUltraCompact-Pretrain_fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-SuperUltraCompact-Pretrain))
 - Compact pretraining, meant for training or interpolating other models

[UltraCompact Pretrain](https://huggingface.co/colpona/dejpeg-models/resolve/main/tflite/small-models/1x-UltraCompact-Pretrain_fp16_t512.tflite?download=true) ([source](https://openmodeldb.info/models/1x-UltraCompact-Pretrain))
 - Compact pretraining, meant for training or interpolating other models

<!-- this readme was still typed out by a real human -->
